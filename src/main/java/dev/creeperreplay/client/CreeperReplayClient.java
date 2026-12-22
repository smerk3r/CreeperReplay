package dev.creeperreplay.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class CreeperReplayClient implements ClientModInitializer {
    private static KeyMapping openControls;

    @Override
    public void onInitializeClient() {
        openControls = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.creeperreplay.open_controls",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.creeperreplay"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openControls.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ReplayControlScreen());
                }
            }
            ReplayManager.tick(client);
        });
    }

    private CreeperReplayClient() {
    }
}
