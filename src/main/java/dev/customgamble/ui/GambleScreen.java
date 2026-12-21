package dev.customgamble.ui;

import dev.customgamble.CustomGambleClient;
import dev.customgamble.auction.AuctionManager;
import dev.customgamble.game.BlackjackGame;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class GambleScreen extends Screen {
    private static final String[] TABS = {
            "Overview", "Giveaways", "Blackjack", "HUD",
            "Tools", "Themes", "Settings"
    };

    private int tab = 0;
    private final List<EditBox> fields = new ArrayList<>();

    private EditBox channel, login, oauth, giveawayWord, giveawayTime;
    private EditBox player, customBet, auctionItem, auctionTime, auctionRegex;

    private String note = "Ready";

    public GambleScreen() {
        super(Component.literal("Custom Gamble"));
    }

    @Override
    protected void init() {
        fields.clear();

        int left = width / 2 - 190;
        int top = 58;
        int w = 380;

        for (int i = 0; i < TABS.length; i++) {
            final int index = i;
            int x = left + i * 54;

            if (x + 52 > width - 8) {
                x = 8 + i * Math.max(42, (width - 16) / TABS.length);
            }

            addRenderableWidget(Button.builder(
                    Component.literal(TABS[i].substring(0, Math.min(3, TABS[i].length()))),
                    b -> {
                        tab = index;
                        rebuild();
                    }).bounds(x, 30, 50, 20).build());
        }

        addRenderableWidget(Button.builder(
                Component.literal("X"), b -> onClose()
        ).bounds(width - 30, 8, 22, 20).build());

        switch (tab) {
            case 0 -> overview(left, top, w);
            case 1 -> giveaways(left, top, w);
            case 2 -> blackjack(left, top, w);
            case 3 -> hud(left, top, w);
            case 4 -> tools(left, top, w);
            case 5 -> themes(left, top, w);
            case 6 -> settings(left, top, w);
        }
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    private void label(GuiGraphicsExtractor g, String text,
                       int x, int y, int color) {
        g.text(font, text, x, y, color);
    }

    private void box(GuiGraphicsExtractor g, int x, int y,
                     int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
        g.outline(x, y, w, h, 0xff5c536e);
    }

    private EditBox field(String hint, int x, int y, int w) {
        EditBox f = new EditBox(
                font, x, y, w, 20, Component.literal(hint)
        );
        f.setHint(Component.literal(hint));
        addRenderableWidget(f);
        fields.add(f);
        return f;
    }

    private void action(String text, int x, int y, int w, Runnable r) {
        addRenderableWidget(Button.builder(
                Component.literal(text), b -> r.run()
        ).bounds(x, y, w, 20).build());
    }

    private void overview(int x, int y, int w) {
        action("Refresh stats", x, y, 110,
                () -> note = "Session statistics refreshed");

        action("New session", x + 118, y, 100,
                () -> note = "New session started");

        action("Open Giveaway", x + 226, y, 120,
                () -> {
                    tab = 1;
                    rebuild();
                });

        action("Open Blackjack", x, y + 28, 130,
                () -> {
                    tab = 2;
                    rebuild();
                });

        action("Open Auction Tools", x + 138, y + 28, 160,
                () -> {
                    tab = 4;
                    rebuild();
                });
    }

    private void giveaways(int x, int y, int w) {
        channel = field("channel name", x, y + 15, 180);
        channel.setValue(CustomGambleClient.CONFIG.twitchChannel);

        login = field("Twitch login username", x + 190, y + 15, 180);
        login.setValue(CustomGambleClient.CONFIG.twitchUsername);

        oauth = field("OAuth token (oauth:... or token)", x, y + 42, 370);
        oauth.setValue(CustomGambleClient.CONFIG.twitchOAuth);

        giveawayWord = field("Entry word", x, y + 82, 180);
        giveawayWord.setValue(CustomGambleClient.CONFIG.giveawayWord);

        giveawayTime = field("Seconds", x + 190, y + 82, 80);
        giveawayTime.setValue(
                String.valueOf(CustomGambleClient.CONFIG.giveawaySeconds)
        );

        action("Connect Twitch", x, y + 110, 120, this::connect);

        action("Start giveaway", x + 130, y + 110, 120, () -> {
            CustomGambleClient.GIVEAWAYS.start(
                    giveawayWord.getValue(),
                    parseInt(giveawayTime.getValue(), 60)
            );
            note = "Giveaway started";
        });

        action("Pick winner / stop", x + 260, y + 110, 110,
                () -> CustomGambleClient.GIVEAWAYS.stop());
    }

    private void blackjack(int x, int y, int w) {
        player = field("Player's Twitch name", x, y, 180);
        player.setValue(CustomGambleClient.CONFIG.blackjackPlayer);

        customBet = field("Custom bet (e.g. 2.5M)", x + 190, y, 180);
        customBet.setValue(String.valueOf(CustomGambleClient.BLACKJACK.bet));

        action("2M", x, y + 28, 60, () -> setBet(2_000_000));
        action("4M", x + 66, y + 28, 60, () -> setBet(4_000_000));
        action("6M", x + 132, y + 28, 60, () -> setBet(6_000_000));
        action("8M", x + 198, y + 28, 60, () -> setBet(8_000_000));

        action("Use custom", x + 264, y + 28, 106, () -> {
            long parsed = parseMoney(customBet.getValue());
            if (parsed > 0) {
                setBet(parsed);
            } else {
                note = "Enter a valid positive bet amount";
            }
        });

        action("Deal hand", x, y + 58, 110, () -> {
            CustomGambleClient.CONFIG.blackjackPlayer = player.getValue();
            CustomGambleClient.BLACKJACK.deal(player.getValue());
        });

        action("Dealer hit", x + 118, y + 58, 100,
                () -> CustomGambleClient.BLACKJACK.dealerHit());

        action("Dealer stand", x + 226, y + 58, 110,
                () -> CustomGambleClient.BLACKJACK.dealerStand());
    }

    private void hud(int x, int y, int w) {
        action("Toggle session net HUD: " +
                (CustomGambleClient.CONFIG.hudNet ? "ON" : "OFF"),
                x, y, 250, () -> {
                    CustomGambleClient.CONFIG.hudNet =
                            !CustomGambleClient.CONFIG.hudNet;
                    note = "HUD setting changed";
                });

        action("Toggle giveaway HUD: " +
                (CustomGambleClient.CONFIG.hudGiveaway ? "ON" : "OFF"),
                x, y + 28, 250, () -> {
                    CustomGambleClient.CONFIG.hudGiveaway =
                            !CustomGambleClient.CONFIG.hudGiveaway;
                    note = "HUD setting changed";
                });

        action("Toggle timer HUD: " +
                (CustomGambleClient.CONFIG.hudTimer ? "ON" : "OFF"),
                x, y + 56, 250, () -> {
                    CustomGambleClient.CONFIG.hudTimer =
                            !CustomGambleClient.CONFIG.hudTimer;
                    note = "HUD setting changed";
                });

        action("Toggle winner HUD: " +
                (CustomGambleClient.CONFIG.hudWinner ? "ON" : "OFF"),
                x, y + 84, 250, () -> {
                    CustomGambleClient.CONFIG.hudWinner =
                            !CustomGambleClient.CONFIG.hudWinner;
                    note = "HUD setting changed";
                });
    }

    private void tools(int x, int y, int w) {
        auctionItem = field("Auction item name", x, y, 180);

        auctionTime = field("Duration seconds", x + 190, y, 100);
        auctionTime.setValue("60");

        auctionRegex = field(
                "Minecraft chat bid pattern (named groups: name, amount, unit)",
                x, y + 28, 370
        );
        auctionRegex.setValue(CustomGambleClient.CONFIG.auctionPattern);

        action("Start auction", x, y + 58, 110, () -> {
            CustomGambleClient.CONFIG.auctionPattern = auctionRegex.getValue();
            CustomGambleClient.AUCTION.start(
                    auctionItem.getValue(),
                    parseInt(auctionTime.getValue(), 60),
                    auctionRegex.getValue()
            );
            note = CustomGambleClient.AUCTION.status;
        });

        action("Place local podium", x + 118, y + 58, 140, () -> {
            CustomGambleClient.AUCTION.placeLocalPodium(minecraft);
            note = CustomGambleClient.AUCTION.status;
        });

        action("Remove local podium", x + 266, y + 58, 110, () -> {
            CustomGambleClient.AUCTION.restoreLocalPodium(minecraft);
            note = "Local podium removed";
        });

        action("Simulate a lead change", x, y + 88, 160, () -> {
            if (!CustomGambleClient.AUCTION.running) {
                note = "Start the auction first";
            } else {
                CustomGambleClient.AUCTION.addBid(
                        "ExamplePlayer",
                        Math.max(1,
                                CustomGambleClient.AUCTION.leadingBid + 1_000_000)
                );
            }
        });
    }

    private void themes(int x, int y, int w) {
        String[] themes = {
                "midnight", "emerald", "ruby", "amethyst", "ocean",
                "paper", "spring", "summer", "autumn", "winter"
        };

        for (int i = 0; i < themes.length; i++) {
            String theme = themes[i];
            int col = i % 2;
            int row = i / 2;

            action(theme, x + col * 190, y + row * 28, 180, () -> {
                CustomGambleClient.CONFIG.theme = theme;
                note = "Theme set to " + theme;
            });
        }
    }

    private void settings(int x, int y, int w) {
        action("Save settings", x, y + 24, 120, () -> {
            if (channel != null) {
                CustomGambleClient.CONFIG.twitchChannel = channel.getValue();
            }
            if (login != null) {
                CustomGambleClient.CONFIG.twitchUsername = login.getValue();
            }
            if (oauth != null) {
                CustomGambleClient.CONFIG.twitchOAuth = oauth.getValue();
            }

            CustomGambleClient.CONFIG.save();
            note = "Settings saved";
        });

        action("Disconnect Twitch", x + 130, y + 24, 140,
                () -> CustomGambleClient.TWITCH.disconnect());

        action("Restore podium", x, y + 52, 120,
                () -> CustomGambleClient.AUCTION.restoreLocalPodium(minecraft));
    }

    private void connect() {
        CustomGambleClient.CONFIG.twitchChannel = channel.getValue();
        CustomGambleClient.CONFIG.twitchUsername = login.getValue();
        CustomGambleClient.CONFIG.twitchOAuth = oauth.getValue();

        CustomGambleClient.CONFIG.save();

        CustomGambleClient.TWITCH.connect(
                channel.getValue(),
                login.getValue(),
                oauth.getValue()
        );

        note = "Twitch: " + CustomGambleClient.TWITCH.status;
    }

    private void setBet(long amount) {
        CustomGambleClient.BLACKJACK.setBet(amount);
        CustomGambleClient.CONFIG.blackjackBet = amount;
        note = "Bet set to " + AuctionManager.format(amount);
    }

    private static int parseInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static long parseMoney(String s) {
        if (s == null) return -1;

        String v = s.trim().toUpperCase()
                .replace(",", "")
                .replace("$", "")
                .replace(" ", "");

        try {
            double mult = 1;

            if (v.endsWith("K")) {
                mult = 1_000;
                v = v.substring(0, v.length() - 1);
            } else if (v.endsWith("M")) {
                mult = 1_000_000;
                v = v.substring(0, v.length() - 1);
            } else if (v.endsWith("B")) {
                mult = 1_000_000_000;
                v = v.substring(0, v.length() - 1);
            }

            return (long) (Double.parseDouble(v) * mult);
        } catch (Exception e) {
            return -1;
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.fill(0, 0, width, height, 0x990b0b13);

        int x = width / 2 - 195;
        int y = 58;

        box(graphics, x - 8, 54, 390, height - 70, 0xf0181824);

        label(graphics, "CUSTOM GAMBLE", x, 10, 0xffd6b4ff);
        label(graphics, "Right Shift opens this menu", x, 20, 0xffaaaaaa);
        label(graphics, "Twitch: " + CustomGambleClient.TWITCH.status,
                x, height - 28, 0xffbda6d8);
        label(graphics, note, x, height - 16, 0xfff1c75b);

        switch (tab) {
            case 0 -> {
                label(graphics, "OVERVIEW", x, y, 0xffffffff);
                label(graphics, "Session net: tracked in the session panel",
                        x, y + 22, 0xffcccccc);
                label(graphics, "Received / sent totals: ready for payment feed integration",
                        x, y + 42, 0xffaaaaaa);
                label(graphics, "Recent activity and top payers will appear here as events are added.",
                        x, y + 62, 0xffaaaaaa);
            }

            case 1 -> {
                label(graphics, "GIVEAWAYS", x, y, 0xffffffff);
                label(graphics, "Entries: " +
                        CustomGambleClient.GIVEAWAYS.entrants.size(),
                        x, y + 145, 0xffe7d1ff);
                label(graphics, "Time left: " +
                        CustomGambleClient.GIVEAWAYS.remainingSeconds + "s",
                        x, y + 163, 0xffe7d1ff);
                label(graphics, "Winner: " +
                        CustomGambleClient.GIVEAWAYS.winner,
                        x, y + 181, 0xffe7d1ff);
                label(graphics, "Status: " +
                        CustomGambleClient.GIVEAWAYS.status,
                        x, y + 199, 0xffaaaaaa);
            }

            case 2 -> {
                BlackjackGame game = CustomGambleClient.BLACKJACK;

                label(graphics, "BLACKJACK", x, y, 0xffffffff);
                label(graphics, "Bet: " + AuctionManager.format(game.bet),
                        x, y + 88, 0xffffd36b);
                label(graphics, "Dealer: " + game.dealerHand +
                        " (" + game.dealerScore() + ")",
                        x, y + 112, 0xffffffff);
                label(graphics, game.playerName + ": " +
                        game.playerHand + " (" + game.playerScore() + ")",
                        x, y + 132, 0xffffffff);
                label(graphics, "Commands in Twitch chat: !hit / !stand",
                        x, y + 154, 0xffbda6d8);
                label(graphics, game.status, x, y + 178, 0xffaaaaaa);
                label(graphics, "Record: " + game.wins + "W / " +
                        game.losses + "L / " + game.pushes + "P",
                        x, y + 198, 0xffaaaaaa);
            }

            case 3 -> {
                label(graphics, "HUD", x, y, 0xffffffff);
                label(graphics, "HUD toggles control the on-screen status chips.",
                        x, y + 120, 0xffaaaaaa);
                label(graphics, "The HUD is client-only and visible to you.",
                        x, y + 142, 0xffaaaaaa);
            }

            case 4 -> {
                AuctionManager a = CustomGambleClient.AUCTION;

                label(graphics, "TOOLS / LIVE AUCTION", x, y, 0xffffffff);
                label(graphics, "State: " + a.status,
                        x, y + 118, 0xffaaaaaa);
                label(graphics, "Leading: " +
                        (a.leader.isBlank() ? "—" :
                                a.leader + " • " + AuctionManager.format(a.leadingBid)),
                        x, y + 140, 0xffffd36b);
                label(graphics, "Bids received: " + a.bids.size() +
                        " | Time: " + a.secondsRemaining + "s",
                        x, y + 162, 0xffaaaaaa);
                label(graphics, "Bid parser reads your Minecraft chat using the pattern above.",
                        x, y + 184, 0xffaaaaaa);
                label(graphics, "Place podium to create a local-only block plinth + poof effects.",
                        x, y + 204, 0xffaaaaaa);
            }

            case 5 -> {
                label(graphics, "THEMES", x, y, 0xffffffff);
                label(graphics, "Selected: " +
                        CustomGambleClient.CONFIG.theme,
                        x, y + 175, 0xffd6b4ff);
                label(graphics, "Palette changes are saved in config; more visual polish can be added.",
                        x, y + 196, 0xffaaaaaa);
            }

            case 6 -> {
                label(graphics, "SETTINGS", x, y, 0xffffffff);
                label(graphics, "Config file: .minecraft/config/custom-gamble.json",
                        x, y + 90, 0xffaaaaaa);
                label(graphics, "Twitch OAuth is stored locally. Never share your config file.",
                        x, y + 112, 0xffffc078);
                label(graphics, "Use Save settings after editing connection details.",
                        x, y + 134, 0xffaaaaaa);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        CustomGambleClient.CONFIG.save();
        super.onClose();
    }
}
