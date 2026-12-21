package dev.customgamble.game;

import dev.customgamble.CustomGambleClient;
import java.util.LinkedHashSet;
import java.util.Set;

public final class GiveawayManager {
    public final Set<String> entrants = new LinkedHashSet<>();
    public String keyword = "!blur";
    public int durationSeconds = 60;
    public int remainingSeconds;
    public boolean running;
    public String winner = "";
    public String status = "Giveaway is idle";
    private long endAt;

    public void start(String word, int seconds) {
        keyword = word == null || word.isBlank() ? "!blur" : word.trim();
        durationSeconds = Math.max(5, Math.min(3600, seconds));
        remainingSeconds = durationSeconds;
        entrants.clear(); winner = ""; running = true;
        endAt = System.currentTimeMillis() + durationSeconds * 1000L;
        status = "Type " + keyword + " in chat to enter";
    }

    public void stop() {
        running = false;
        if (entrants.isEmpty()) { status = "No entries"; return; }
        winner = entrants.stream().skip((long)(Math.random() * entrants.size())).findFirst().orElse("");
        status = "Winner: " + winner;
    }

    public void onChat(String author, String message) {
        if (running && message.trim().equalsIgnoreCase(keyword)) entrants.add(author);
    }

    public void tick() {
        if (!running) return;
        remainingSeconds = (int)Math.max(0, (endAt - System.currentTimeMillis() + 999) / 1000);
        if (remainingSeconds <= 0) stop();
    }
}
