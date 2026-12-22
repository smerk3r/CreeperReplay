package dev.creeperreplay.client;

import net.minecraft.client.Minecraft;
import org.jcodec.api.awt.AWTSequenceEncoder;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

/**
 * Captures the visible Minecraft window during a recording and exports those
 * captured frames as an MP4. This is a screen-video export, not world replay playback.
 */
public final class VideoCaptureManager {
    private static Path framesDirectory;
    private static Robot robot;
    private static int frameNumber;
    private static int tickCounter;
    private static volatile String status = "MP4: нет кадров";
    private static final AtomicBoolean exporting = new AtomicBoolean(false);
    private static final int FPS = 5;
    private static final int MAX_WIDTH = 1280;

    private VideoCaptureManager() { }

    public static void start(Minecraft client) {
        try {
            Path root = client.gameDirectory.toPath().resolve("creeperreplay").resolve("video-frames");
            Files.createDirectories(root);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            framesDirectory = root.resolve("capture-" + stamp);
            Files.createDirectories(framesDirectory);
            frameNumber = 0;
            tickCounter = 0;
            robot = new Robot();
            status = "MP4: запись видео";
        } catch (Exception exception) {
            framesDirectory = null;
            status = "MP4 capture unavailable: " + exception.getMessage();
        }
    }

    /** Called from the client tick; captures at 5 fps to limit CPU and disk use. */
    public static void capture(Minecraft client) {
        if (framesDirectory == null || exporting.get()) return;
        if (++tickCounter < 4) return;
        tickCounter = 0;

        try {
            var window = client.getWindow();
            int width = window.getScreenWidth();
            int height = window.getScreenHeight();
            if (width <= 0 || height <= 0) return;

            BufferedImage screenshot = robot.createScreenCapture(
                    new Rectangle(window.getX(), window.getY(), width, height)
            );
            int targetWidth = Math.min(MAX_WIDTH, screenshot.getWidth());
            int targetHeight = Math.max(2, (int) Math.round(
                    screenshot.getHeight() * (targetWidth / (double) screenshot.getWidth())
            ));
            targetWidth &= ~1;
            targetHeight &= ~1;

            BufferedImage frame = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_3BYTE_BGR);
            var graphics = frame.createGraphics();
            graphics.drawImage(screenshot, 0, 0, targetWidth, targetHeight, null);
            graphics.dispose();

            File output = framesDirectory.resolve(String.format("frame-%06d.jpg", frameNumber++)).toFile();
            ImageIO.write(frame, "jpg", output);
            status = "MP4: кадров " + frameNumber;
        } catch (Exception exception) {
            status = "MP4 capture error: " + exception.getMessage();
        }
    }

    public static void stop() {
        robot = null;
        if (frameNumber == 0) status = "MP4: нет кадров для экспорта";
        else status = "MP4: готово кадров " + frameNumber;
    }

    public static void chooseExportLocation() {
        if (exporting.get()) {
            status = "MP4: экспорт уже выполняется";
            return;
        }
        if (framesDirectory == null || frameNumber == 0) {
            status = "MP4: сначала запиши игровой момент";
            return;
        }

        SwingUtilities.invokeLater(() -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Сохранить видео CreeperReplay");
            chooser.setSelectedFile(new File("CreeperReplay.mp4"));
            chooser.setFileFilter(new FileNameExtensionFilter("Видео MP4 (*.mp4)", "mp4"));
            if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return;

            File selected = chooser.getSelectedFile();
            String fileName = selected.getName().toLowerCase().endsWith(".mp4")
                    ? selected.getName() : selected.getName() + ".mp4";
            Path destination = selected.toPath().resolveSibling(fileName);
            if (!exporting.compareAndSet(false, true)) return;
            status = "MP4: экспорт...";
            Thread worker = new Thread(() -> encode(destination), "CreeperReplay-MP4-Export");
            worker.setDaemon(true);
            worker.start();
        });
    }

    private static void encode(Path destination) {
        try {
            List<Path> frames;
            try (Stream<Path> stream = Files.list(framesDirectory)) {
                frames = stream.filter(path -> path.getFileName().toString().endsWith(".jpg"))
                        .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                        .toList();
            }
            if (frames.isEmpty()) throw new IllegalStateException("No captured frames");
            Files.createDirectories(destination.toAbsolutePath().getParent());
            AWTSequenceEncoder encoder = AWTSequenceEncoder.createSequenceEncoder(destination.toFile(), FPS);
            for (Path framePath : frames) {
                BufferedImage frame = ImageIO.read(framePath.toFile());
                if (frame != null) encoder.encodeImage(frame);
            }
            encoder.finish();
            status = "MP4 saved: " + destination.getFileName();
        } catch (Exception exception) {
            status = "MP4 export failed: " + exception.getMessage();
        } finally {
            exporting.set(false);
        }
    }

    public static String status() { return status; }
}
