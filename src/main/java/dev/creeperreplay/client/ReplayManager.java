package dev.creeperreplay.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Records a lightweight camera path and a separate gameplay-window video capture. */
public final class ReplayManager {
    public enum State { IDLE, RECORDING, PAUSED }

    public record CameraFrame(long tick, double x, double y, double z, float yaw, float pitch) { }

    private static final List<CameraFrame> FRAMES = new ArrayList<>();
    private static State state = State.IDLE;
    private static long elapsedTicks;
    private static boolean smoothCamera = true;
    private static String lastSaved = "No replay saved yet";

    private ReplayManager() { }

    public static void start(Minecraft client) {
        FRAMES.clear();
        elapsedTicks = 0;
        state = State.RECORDING;
        VideoCaptureManager.start(client);
    }

    public static void togglePause() {
        if (state == State.RECORDING) state = State.PAUSED;
        else if (state == State.PAUSED) state = State.RECORDING;
    }

    public static void stop(Minecraft client) {
        if (state == State.IDLE) return;
        state = State.IDLE;
        VideoCaptureManager.stop();
        if (FRAMES.isEmpty()) {
            lastSaved = "Empty replay - nothing to save";
            return;
        }
        save(client);
    }

    public static void tick(Minecraft client) {
        if (state != State.RECORDING) return;
        VideoCaptureManager.capture(client);
        LocalPlayer player = client.player;
        if (player == null || client.level == null) return;
        elapsedTicks++;
        if ((elapsedTicks & 1L) == 0L) {
            FRAMES.add(new CameraFrame(elapsedTicks, player.getX(), player.getY(), player.getZ(),
                    player.getYRot(), player.getXRot()));
        }
    }

    private static void save(Minecraft client) {
        try {
            Path directory = client.gameDirectory.toPath().resolve("creeperreplay").resolve("replays");
            Files.createDirectories(directory);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            Path output = directory.resolve("replay-" + stamp + ".crp");
            StringBuilder json = new StringBuilder(128 + FRAMES.size() * 100);
            json.append("{\n  \"format\": 1,\n  \"type\": \"camera_path\",\n")
                    .append("  \"smooth_camera\": ").append(smoothCamera).append(",\n")
                    .append("  \"frames\": [\n");
            for (int i = 0; i < FRAMES.size(); i++) {
                CameraFrame frame = FRAMES.get(i);
                json.append("    {\"tick\":").append(frame.tick())
                        .append(",\"x\":").append(frame.x())
                        .append(",\"y\":").append(frame.y())
                        .append(",\"z\":").append(frame.z())
                        .append(",\"yaw\":").append(frame.yaw())
                        .append(",\"pitch\":").append(frame.pitch()).append("}");
                if (i + 1 < FRAMES.size()) json.append(',');
                json.append('\n');
            }
            json.append("  ]\n}\n");
            Files.writeString(output, json, StandardCharsets.UTF_8);
            lastSaved = output.getFileName().toString();
        } catch (IOException exception) {
            lastSaved = "Save failed: " + exception.getMessage();
        }
    }

    public static State state() { return state; }
    public static int frameCount() { return FRAMES.size(); }
    public static long elapsedTicks() { return elapsedTicks; }
    public static boolean smoothCamera() { return smoothCamera; }
    public static void toggleSmoothCamera() { smoothCamera = !smoothCamera; }
    public static String lastSaved() { return lastSaved; }
}
