package com.family.challenge;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class GameNightTest {
    @Test
    void roundKeepsAnswersPrivateAndAwardsBothPlayersForATie() {
        GameNight g = GameNight.create("", "trips", 1);
        var alex = g.join("Alex");
        var robin = g.join("Robin");
        g.next("", 3, 0, "lobby");
        assertEquals(3, g.current().prompt);
        g.answer(alex, 1, "A picnic blanket");
        assertFalse(g.view(robin).toString().contains("A picnic blanket"));
        assertThrows(ResponseStatusException.class, () -> g.next("", null, 1, "writing"));
        g.answer(robin, 1, "A spare wheel");
        g.next("", null, 1, "writing");
        String alexAnswer = g.current().entries.stream().filter(e -> e.author().equals("Alex")).findFirst().orElseThrow().id();
        String robinAnswer = g.current().entries.stream().filter(e -> e.author().equals("Robin")).findFirst().orElseThrow().id();
        assertFalse(g.view(alex).get("choices").toString().contains("Robin"));
        assertThrows(ResponseStatusException.class, () -> g.vote(alex, 1, alexAnswer));
        g.vote(alex, 1, robinAnswer);
        g.vote(alex, 1, robinAnswer);
        g.vote(robin, 1, alexAnswer);
        g.next("", null, 1, "voting");
        g.next("", null, 1, "reveal");
        assertEquals(java.util.Map.of("Alex", 1, "Robin", 1), g.view(null).get("scores"));
        g.reset();
        assertEquals(2, g.players.size());
        assertTrue(g.rounds.isEmpty());
    }

    @Test
    void failedUpdateKeepsPreviousSaveAndDiscardRemovesIt(@TempDir Path directory) throws Exception {
        var mapper = new ObjectMapper();
        var store = new GameStore(mapper, directory.toString());
        var night = GameNight.create("Friday", "imagine", 2);
        store.create(night);
        store.update(night.code, g -> g.join("Drew"));
        assertThrows(ResponseStatusException.class, () -> store.update(night.code, g -> {
            g.join("Pat");
            g.join("Drew");
        }));
        assertEquals(1, store.current().players.size());
        var recovered = new GameStore(mapper, directory.toString());
        assertEquals(store.current().players, recovered.current().players);
        recovered.discard(night.code);
        assertNull(new GameStore(mapper, directory.toString()).current());
    }
}
