package dev.creeperreplay.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class CreeperReplayClient implements ClientModInitializer {
    private static KeyMapping openControls;
    private static KeyMapping startRecording;
    private static KeyMapping stopRecording;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("creeperreplay", "main")
        );
        openControls = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.creeperreplay.open_controls",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_0,
                category
        ));
        startRecording = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.creeperreplay.start_recording",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F9,
                category
        ));
        stopRecording = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.creeperreplay.stop_recording",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F10,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openControls.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ReplayControlScreen());
                }
            }
            while (startRecording.consumeClick()) {
                if (client.player != null && client.level != null) {
                    ReplayManager.start(client);
                }
            }
            while (stopRecording.consumeClick()) {
                ReplayManager.stop(client);
            }
            ReplayManager.tick(client);
        });
    }

    public static KeyMapping openControlsKey() { return openControls; }
    public static KeyMapping startRecordingKey() { return startRecording; }
    public static KeyMapping stopRecordingKey() { return stopRecording; }
}
