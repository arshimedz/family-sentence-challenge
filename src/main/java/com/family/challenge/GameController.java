package com.family.challenge;

import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.net.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class GameController {
    private final GameStore store;
    GameController(GameStore store) { this.store = store; }

    public record Action(String code, String name, String pack, int limit, int number,
                         String phase, String text, String choice, Integer promptIndex) {}

    private boolean host(HttpServletRequest req) throws UnknownHostException {
        return Set.of("localhost","127.0.0.1","[::1]","::1").contains(req.getServerName())
            && InetAddress.getByName(req.getRemoteAddr()).isLoopbackAddress();
    }

    private List<String> addresses(HttpServletRequest req) throws SocketException {
        List<String> urls = new ArrayList<>();
        for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!nic.isUp() || nic.isLoopback()) continue;
            for (InetAddress ip : Collections.list(nic.getInetAddresses()))
                if (ip instanceof Inet4Address)
                    urls.add("http://" + ip.getHostAddress() + ":" + req.getLocalPort());
        }
        return urls;
    }

    private GameNight.Player player(GameNight g, String token) {
        return g.players.stream().filter(p -> p.token().equals(token)).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "rejoin"));
    }

    @GetMapping("/state")
    public Map<String,Object> state(HttpServletRequest req, @RequestParam(defaultValue="") String code,
            @RequestParam(defaultValue="false") boolean guest,
            @RequestHeader(value="X-Player",defaultValue="") String token) throws IOException {
        boolean isHost = !guest && host(req);
        GameNight g = store.current();
        Map<String,Object> state = new LinkedHashMap<>();
        state.put("host", isHost);
        if (isHost) state.put("addresses", addresses(req));
        if (g != null && (isHost || g.code.equals(code))) {
            if (!isHost && token.isEmpty()) {
                state.put("joinable", g.phase.equals("lobby"));
                state.put("name", g.name);
            } else state.put("game", g.view(isHost ? null : player(g, token)));
        } else if (!isHost && !code.isEmpty()) throw GameNight.bad("roomGone");
        return state;
    }

    @PostMapping(value="/{action}",headers="X-Game=1", consumes=MediaType.APPLICATION_JSON_VALUE)
    public Map<String,String> action(@PathVariable String action, @RequestBody Action a,
            HttpServletRequest req, @RequestHeader(value="X-Player", defaultValue="") String token) throws IOException {
        if (Set.of("create","advance","rematch","discard").contains(action) && !host(req))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "hostOnly");
        switch (action) {
            case "create" -> store.create(GameNight.create(a.name(),a.pack(),a.limit()));
            case "join" -> {
                String[] joined = new String[1];
                store.update(a.code(), g -> joined[0] = g.join(a.name()).token());
                return Map.of("token", joined[0]);
            }
            case "advance" -> store.update(a.code(), g -> g.next(a.text(),a.promptIndex(),a.number(),a.phase()));
            case "answer" -> store.update(a.code(), g -> g.answer(player(g,token),a.number(),a.text()));
            case "vote" -> store.update(a.code(), g -> g.vote(player(g,token),a.number(),a.choice()));
            case "rematch" -> store.update(a.code(), g -> {
                GameNight.require(g.phase.equals("finished"), "stale");
                g.reset();
            });
            case "discard" -> store.discard(a.code());
            default -> throw GameNight.bad("unknown");
        }
        return Map.of();
    }

    @GetMapping(value="/qr",produces="image/svg+xml")
    public String qr(@RequestParam String url) throws WriterException {
        GameNight.require(url.matches("http://[0-9.]+:[0-9]+/\\?room=[0-9]{6}"), "invalidText");
        BitMatrix m = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, 1, 1);
        StringBuilder svg = new StringBuilder("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 ")
            .append(m.getWidth()).append(" ").append(m.getHeight()).append("' shape-rendering='crispEdges'><rect width='100%' height='100%' fill='white'/><path d='");
        for (int y=0;y<m.getHeight();y++) for (int x=0;x<m.getWidth();x++)
            if (m.get(x,y)) svg.append("M").append(x).append(" ").append(y).append("h1v1h-1z");
        return svg.append("'/></svg>").toString();
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String,String>> error(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", Objects.toString(e.getReason(),"unknown")));
    }
}
