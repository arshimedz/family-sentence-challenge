package com.family.challenge;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.file.*;
import java.util.function.Consumer;

@Component
public class GameStore {
    private final ObjectMapper json;
    private final Path file;
    private GameNight active;

    GameStore(ObjectMapper json, @Value("${game.directory}") String directory) throws IOException {
        this.json = json;
        Path dir = Files.createDirectories(Path.of(directory));
        file = dir.resolve("active.json");
        if (Files.exists(file)) active = json.readValue(file.toFile(), GameNight.class);
    }

    synchronized GameNight current() { return active; }

    synchronized void create(GameNight game) throws IOException {
        GameNight.require(active == null, "activeRoom");
        save(game);
    }

    synchronized GameNight update(String code, Consumer<GameNight> action) throws IOException {
        GameNight.require(active != null && active.code.equals(code), "roomGone");
        GameNight copy = json.convertValue(active, GameNight.class);
        action.accept(copy);
        save(copy);
        return copy;
    }

    private void save(GameNight game) throws IOException {
        Path tmp = Files.createTempFile(file.getParent(), "night-", ".tmp");
        try {
            json.writeValue(tmp.toFile(), game);
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            active = game;
        } finally { Files.deleteIfExists(tmp); }
    }

    synchronized void discard(String code) throws IOException {
        GameNight.require(active != null && active.code.equals(code), "roomGone");
        Files.delete(file);
        active = null;
    }
}
