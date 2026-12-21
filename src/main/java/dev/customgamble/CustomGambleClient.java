
package dev.customgamble;

import com.mojang.blaze3d.platform.InputConstants;
import dev.customgamble.auction.AuctionManager;
import dev.customgamble.chat.TwitchChatClient;
import dev.customgamble.game.BlackjackGame;
import dev.customgamble.game.GiveawayManager;
import dev.customgamble.ui.GambleScreen;
import dev.customgamble.util.Config;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class CustomGambleClient implements ClientModInitializer {
    public static final String MOD_ID = "customgamble";
    public static final Config CONFIG = new Config();
    public static final TwitchChatClient TWITCH = new TwitchChatClient();
    public static final GiveawayManager GIVEAWAYS = new GiveawayManager();
    public static final BlackjackGame BLACKJACK = new BlackjackGame();
    public static final AuctionManager AUCTION = new AuctionManager();

    private static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        CONFIG.load();

        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.customgamble.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new GambleScreen());
                }
            }

            GIVEAWAYS.tick();
            BLACKJACK.tick();
            AUCTION.tick(client);
            TWITCH.tick();
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            String line = message.getString();
            AUCTION.onMinecraftChat(line);
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            TWITCH.disconnect();
            CONFIG.save();
            AUCTION.restoreLocalPodium(Minecraft.getInstance());
        }, "custom-gamble-shutdown"));
    }

    public static void status(String message) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null) {
            mc.player.sendSystemMessage(
                    Component.literal("[Custom Gamble] " + message)
            );
        }
    }
}
