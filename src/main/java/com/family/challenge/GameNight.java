package com.family.challenge;

import java.security.SecureRandom;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class GameNight {
    private static final SecureRandom RANDOM = new SecureRandom();
    static final List<String> PACKS = List.of("everyday", "trips", "imagine");
    public String code;
    public String name;
    public String pack;
    public int limit;
    public String phase = "lobby";
    public List<Player> players = new ArrayList<>();
    public List<Round> rounds = new ArrayList<>();
    public List<Integer> deck = new ArrayList<>();

    public record Player(String token, String name) {}
    public record Entry(String id, String author, String text) {}

    public static class Round {
        public int prompt;
        public String custom;
        public List<Entry> entries = new ArrayList<>();
        public Map<String,String> votes = new HashMap<>();
    }

    static GameNight create(String name, String pack, int limit) {
        require(pack != null && PACKS.contains(pack) && limit >= 1 && limit <= 5, "settings");
        GameNight g = new GameNight();
        g.code = String.valueOf(100000 + RANDOM.nextInt(900000));
        g.name = clean(name, 48, true);
        g.pack = pack;
        g.limit = limit;
        g.reset();
        return g;
    }

    void reset() {
        phase = "lobby";
        rounds.clear();
        deck = new ArrayList<>(List.of(0,1,2,3,4));
        Collections.shuffle(deck, RANDOM);
    }

    Player join(String nickname) {
        require(phase.equals("lobby"), "started");
        String name = clean(nickname, 28, false);
        require(players.stream().noneMatch(p -> p.name.equalsIgnoreCase(name)), "nameTaken");
        Player player = new Player(UUID.randomUUID().toString(), name);
        players.add(player);
        return player;
    }

    Round current() { return rounds.get(rounds.size()-1); }

    void next(String custom, Integer promptIndex, int expectedRound, String expectedPhase) {
        require(expectedRound == rounds.size() && phase.equals(expectedPhase), "stale");
        switch (phase) {
            case "lobby", "reveal" -> {
                if (rounds.size() == limit) { phase = "finished"; return; }
                require(players.size() >= 2, "twoPlayers");
                Round round = new Round();
                if (promptIndex != null) {
                    int index = deck.indexOf(promptIndex);
                    require(index >= rounds.size(), "stale");
                    Collections.swap(deck, rounds.size(), index);
                }
                round.prompt = deck.get(rounds.size());
                round.custom = clean(custom, 220, true);
                rounds.add(round);
                phase = "writing";
            }
            case "writing" -> {
                require(current().entries.size() >= 2, "twoAnswers");
                Collections.shuffle(current().entries, RANDOM);
                phase = "voting";
            }
            case "voting" -> {
                require(!current().votes.isEmpty(), "oneVote");
                phase = "reveal";
            }
            default -> throw bad("stale");
        }
    }

    void answer(Player p, int number, String text) {
        require(phase.equals("writing") && rounds.size() == number, "stale");
        require(current().entries.stream().noneMatch(e -> e.author.equals(p.name)), "alreadyAnswered");
        current().entries.add(new Entry(UUID.randomUUID().toString(), p.name, clean(text, 240, false)));
    }

    void vote(Player p, int number, String id) {
        require(phase.equals("voting") && rounds.size() == number, "stale");
        require(current().entries.stream().anyMatch(e -> e.id.equals(id) && !e.author.equals(p.name)), "invalidVote");
        current().votes.put(p.name, id);
    }

    Map<String,Object> view(Player viewer) {
        Map<String,Object> v = new LinkedHashMap<>();
        v.put("code", code); v.put("name", name); v.put("pack", pack);
        v.put("limit", limit); v.put("phase", phase); v.put("number", rounds.size());
        v.put("players", players.stream().map(Player::name).toList());
        if (viewer != null) v.put("me", viewer.name);
        else if (rounds.size() < limit && (phase.equals("lobby") || phase.equals("reveal")))
            v.put("available", deck.subList(rounds.size(), deck.size()));
        if (phase.equals("finished")) {
            Map<String,Integer> scores = new LinkedHashMap<>();
            players.forEach(p -> scores.put(p.name, 0));
            for (Round r : rounds) for (Entry e : r.entries)
                scores.merge(e.author, count(r,e), Integer::sum);
            v.put("scores", scores);
            v.put("history", rounds.stream().map(this::reveal).toList());
        } else if (!rounds.isEmpty()) {
            Round r = current();
            v.put("prompt", r.prompt); v.put("custom", r.custom);
            v.put("answers", r.entries.size()); v.put("votes", r.votes.size());
            if (viewer != null) {
                v.put("answered", r.entries.stream().anyMatch(e -> e.author.equals(viewer.name)));
                v.put("selection", r.votes.getOrDefault(viewer.name, ""));
            }
            if (phase.equals("voting"))
                v.put("choices", r.entries.stream().map(e -> Map.of("id",e.id,"text",e.text,
                    "own",viewer != null && viewer.name.equals(e.author))).toList());
            if (phase.equals("reveal")) v.put("result", reveal(r));
        }
        return v;
    }

    private int count(Round r, Entry e) { return Collections.frequency(r.votes.values(), e.id); }

    private Map<String,Object> reveal(Round r) {
        var ranked = r.entries.stream().sorted(Comparator.comparingInt((Entry e) -> count(r,e)).reversed())
            .map(e -> Map.of("name", e.author, "text", e.text, "points", count(r,e))).toList();
        return Map.of("prompt", r.prompt, "custom", r.custom, "entries", ranked);
    }

    static String clean(String value, int max, boolean optional) {
        String s = value == null ? "" : value.strip();
        require((optional || !s.isEmpty()) && s.length() <= max, "invalidText");
        return s;
    }
    static void require(boolean ok, String key) { if (!ok) throw bad(key); }
    static ResponseStatusException bad(String key) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, key); }
}
