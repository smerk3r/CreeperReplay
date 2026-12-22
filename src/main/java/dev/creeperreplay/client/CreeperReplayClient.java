package dev.creeperreplay.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.resources.Identifier;
import dev.creeperreplay.mixin.client.OptionsKeyMappingsAccessor;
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
        openControls = new KeyMapping("key.creeperreplay.open_controls",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_0, category);
        startRecording = new KeyMapping("key.creeperreplay.start_recording",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F9, category);
        stopRecording = new KeyMapping("key.creeperreplay.stop_recording",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F10, category);
    }

    public static void registerKeyMappings(Options options) {
        if (openControls == null) return;
        KeyMapping[] original = options.keyMappings;
        KeyMapping[] extended = java.util.Arrays.copyOf(original, original.length + 3);
        extended[original.length] = openControls;
        extended[original.length + 1] = startRecording;
        extended[original.length + 2] = stopRecording;
        ((OptionsKeyMappingsAccessor) (Object) options).creeperReplay$setKeyMappings(extended);
        KeyMapping.resetMapping();
    }

    public static void onClientTick(Minecraft client) {
        if (openControls == null) return;
        while (openControls.consumeClick()) {
            if (client.screen == null) client.setScreen(new ReplayControlScreen());
        }
        while (startRecording.consumeClick()) {
            if (client.player != null && client.level != null) ReplayManager.start(client);
        }
        while (stopRecording.consumeClick()) ReplayManager.stop(client);
        ReplayManager.tick(client);
    }

    public static KeyMapping openControlsKey() { return openControls; }
    public static KeyMapping startRecordingKey() { return startRecording; }
    public static KeyMapping stopRecordingKey() { return stopRecording; }
}
