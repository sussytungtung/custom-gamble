
package dev.customgamble.chat;

import dev.customgamble.CustomGambleClient;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicBoolean;

public final class TwitchChatClient implements WebSocket.Listener {
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private volatile WebSocket socket;
    private volatile boolean connected;
    private final AtomicBoolean connecting = new AtomicBoolean(false);
    private final StringBuilder incoming = new StringBuilder();

    public volatile String status = "Disconnected";
    public volatile String lastMessage = "";

    public void connect(String channel, String username, String oauth) {
        disconnect();

        String ch = clean(channel);
        String user = clean(username);
        String token = oauth == null ? "" : oauth.trim();

        if (token.toLowerCase(Locale.ROOT).startsWith("oauth:")) {
            token = token.substring(6);
        }

        if (ch.isBlank() || user.isBlank() || token.isBlank()) {
            status = "Enter channel, Twitch username, and OAuth token";
            return;
        }

        final String authToken = token;

        if (!connecting.compareAndSet(false, true)) return;

        status = "Connecting…";

        http.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .buildAsync(URI.create("wss://irc-ws.chat.twitch.tv:443"), this)
                .whenComplete((ws, error) -> {
                    connecting.set(false);

                    if (error != null) {
                        status = "Connection failed: " + error.getMessage();
                        return;
                    }

                    socket = ws;

                    send("PASS oauth:" + authToken);
                    send("NICK " + user);
                    send("CAP REQ :twitch.tv/tags twitch.tv/commands");
                    send("JOIN #" + ch);

                    status = "Joining #" + ch + "…";
                });
    }

    public void disconnect() {
        connected = false;

        WebSocket old = socket;
        socket = null;

        if (old != null) {
            old.sendClose(WebSocket.NORMAL_CLOSURE, "disconnect");
        }

        status = "Disconnected";
    }

    public void tick() {
    }

    private void send(String line) {
        WebSocket ws = socket;

        if (ws != null) {
            ws.sendText(line + "\r\n", true);
        }
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        socket = webSocket;
        webSocket.request(1);
    }

    @Override
    public CompletionStage<?> onText(
            WebSocket webSocket,
            CharSequence data,
            boolean last
    ) {
        synchronized (incoming) {
            incoming.append(data);

            int cut;

            while ((cut = incoming.indexOf("\r\n")) >= 0) {
                String line = incoming.substring(0, cut);
                incoming.delete(0, cut + 2);
                handleLine(line);
            }
        }

        webSocket.request(1);
        return null;
    }

    private void handleLine(String line) {
        if (line.startsWith("PING")) {
            send("PONG :tmi.twitch.tv");
            return;
        }

        if (line.contains(" 001 ")) {
            connected = true;
            status = "Connected";
            return;
        }

        if (line.contains("  NOTICE ")) {
            status = "Twitch notice: " +
                    line.substring(Math.min(
                            line.indexOf("NOTICE") + 7,
                            line.length()
                    ));
            return;
        }

        int priv = line.indexOf(" PRIVMSG #");

        if (priv < 0) return;

        int bang = line.indexOf('!');
        String author = bang > 1
                ? line.substring(1, bang)
                : "unknown";

        int colon = line.indexOf(" :", priv);

        if (colon < 0) return;

        String body = line.substring(colon + 2).trim();

        lastMessage = author + ": " + body;

        CustomGambleClient.GIVEAWAYS.onChat(author, body);
        CustomGambleClient.BLACKJACK.onChat(author, body);
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        connected = false;
        status = "Twitch error: " + error.getMessage();
    }

    @Override
    public CompletionStage<?> onClose(
            WebSocket webSocket,
            int statusCode,
            String reason
    ) {
        connected = false;
        status = "Disconnected (" + statusCode + ")";
        return null;
    }

    public boolean isConnected() {
        return connected;
    }

    private static String clean(String s) {
        return s == null
                ? ""
                : s.trim().replace("#", "").toLowerCase(Locale.ROOT);
    }
}
