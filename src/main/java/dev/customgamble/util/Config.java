package dev.customgamble.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path path = FabricLoader.getInstance().getConfigDir().resolve("custom-gamble.json");

    public String twitchChannel = "";
    public String twitchUsername = "";
    public String twitchOAuth = "";
    public String giveawayWord = "!blur";
    public int giveawaySeconds = 60;
    public String theme = "midnight";
    public boolean hudNet = true;
    public boolean hudGiveaway = true;
    public boolean hudTimer = true;
    public boolean hudWinner = true;
    public boolean showLocalPodium = true;
    public String auctionPattern = "(?i)(?<name>[A-Za-z0-9_]{2,16})\\s+(?:bid|offered)\\s+\\$?(?<amount>[0-9,.]+)\\s*(?<unit>[kmb])?";
    public String blackjackPlayer = "";
    public long blackjackBet = 2_000_000L;

    public void load() {
        try {
            if (Files.exists(path)) {
                Config loaded = GSON.fromJson(Files.readString(path), Config.class);
                if (loaded != null) copyFrom(loaded);
            }
        } catch (Exception e) {
            System.err.println("[Custom Gamble] Could not load config: " + e.getMessage());
        }
    }

    public void save() {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[Custom Gamble] Could not save config: " + e.getMessage());
        }
    }

    private void copyFrom(Config c) {
        twitchChannel = c.twitchChannel;
        twitchUsername = c.twitchUsername;
        twitchOAuth = c.twitchOAuth;
        giveawayWord = c.giveawayWord;
        giveawaySeconds = c.giveawaySeconds;
        theme = c.theme;
        hudNet = c.hudNet;
        hudGiveaway = c.hudGiveaway;
        hudTimer = c.hudTimer;
        hudWinner = c.hudWinner;
        showLocalPodium = c.showLocalPodium;
        auctionPattern = c.auctionPattern;
        blackjackPlayer = c.blackjackPlayer;
        blackjackBet = c.blackjackBet;
    }
}
