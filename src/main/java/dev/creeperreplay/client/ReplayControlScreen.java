package dev.creeperreplay.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ReplayControlScreen extends Screen {
    private static final int LEFT = 14;
    private static final int TOP = 28;
    private static final int WIDTH = 232;
    private static final int PANEL_HEIGHT = 366;

    public ReplayControlScreen() {
        super(Component.translatable("screen.creeperreplay.title"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(LEFT, TOP, LEFT + WIDTH, TOP + PANEL_HEIGHT, 0xE8171822);
        graphics.fill(LEFT, TOP, LEFT + WIDTH, TOP + 28, 0xFF25283A);
        graphics.drawString(font, "CREEPERREPLAY", LEFT + 10, TOP + 10, 0xFFF0F0FF, false);

        drawButton(graphics, Component.translatable("screen.creeperreplay.start").getString(),
                TOP + 42, 0xFF285C45, mouseX, mouseY);
        String pauseLabel = ReplayManager.state() == ReplayManager.State.PAUSED
                ? Component.translatable("screen.creeperreplay.resume").getString()
                : Component.translatable("screen.creeperreplay.pause").getString();
        drawButton(graphics, pauseLabel, TOP + 78, 0xFF42445C, mouseX, mouseY);
        drawButton(graphics, Component.translatable("screen.creeperreplay.stop_save").getString(),
                TOP + 114, 0xFF653B43, mouseX, mouseY);

        graphics.drawString(font, Component.translatable("screen.creeperreplay.camera_path"),
                LEFT + 10, TOP + 152, 0xFFB9BCD0, false);
        graphics.drawString(font, Component.translatable("screen.creeperreplay.motion",
                        ReplayManager.smoothCamera()
                                ? Component.translatable("screen.creeperreplay.smooth")
                                : Component.translatable("screen.creeperreplay.instant")),
                LEFT + 10, TOP + 170, 0xFFE7E8F4, false);
        graphics.drawString(font, Component.translatable("screen.creeperreplay.samples",
                ReplayManager.frameCount()), LEFT + 10, TOP + 188, 0xFF9EA2B8, false);
        graphics.drawString(font, ReplayManager.lastSaved(), LEFT + 10, TOP + 206,
                0xFF9EA2B8, false);

        graphics.fill(LEFT + 8, TOP + 228, LEFT + WIDTH - 8, TOP + 229, 0x665F6380);
        graphics.drawString(font, Component.translatable("screen.creeperreplay.shortcuts"),
                LEFT + 10, TOP + 237, 0xFFD8D9E8, false);
        graphics.drawString(font, Component.translatable("screen.creeperreplay.start_hint",
                        CreeperReplayClient.startRecordingKey().getTranslatedKeyMessage()),
                LEFT + 10, TOP + 251, 0xFF9FE0B6, false);
        graphics.drawString(font, Component.translatable("screen.creeperreplay.stop_hint",
                        CreeperReplayClient.stopRecordingKey().getTranslatedKeyMessage()),
                LEFT + 10, TOP + 265, 0xFFE6A5A5, false);
        graphics.drawString(font, Component.translatable("screen.creeperreplay.menu_hint",
                        CreeperReplayClient.openControlsKey().getTranslatedKeyMessage()),
                LEFT + 10, TOP + 279, 0xFFB9C9F0, false);
        graphics.drawString(font, Component.translatable("screen.creeperreplay.rebind_hint"),
                LEFT + 10, TOP + 293, 0xFF9297AE, false);

        drawButton(graphics, Component.translatable("screen.creeperreplay.export_mp4").getString(),
                TOP + 316, 0xFF454A78, mouseX, mouseY);
        graphics.drawString(font, VideoCaptureManager.status(),
                LEFT + 10, TOP + 350, 0xFFB9BCD0, false);
        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawButton(GuiGraphics graphics, String label, int y, int color, int mouseX, int mouseY) {
        boolean hovered = mouseX >= LEFT + 8 && mouseX <= LEFT + WIDTH - 8
                && mouseY >= y && mouseY <= y + 27;
        graphics.fill(LEFT + 8, y, LEFT + WIDTH - 8, y + 27, hovered ? 0xFF777B9A : color);
        graphics.drawCenteredString(font, label, LEFT + WIDTH / 2, y + 9, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mouseX = click.x();
        double mouseY = click.y();
        if (inside(mouseX, mouseY, TOP + 42)) ReplayManager.start(Minecraft.getInstance());
        else if (inside(mouseX, mouseY, TOP + 78)) ReplayManager.togglePause();
        else if (inside(mouseX, mouseY, TOP + 114)) ReplayManager.stop(Minecraft.getInstance());
        else if (mouseX >= LEFT + 8 && mouseX <= LEFT + WIDTH - 8
                && mouseY >= TOP + 164 && mouseY <= TOP + 186) ReplayManager.toggleSmoothCamera();
        else if (inside(mouseX, mouseY, TOP + 316)) VideoCaptureManager.chooseExportLocation();
        else return super.mouseClicked(click, doubled);
        return true;
    }

    private boolean inside(double x, double y, int top) {
        return x >= LEFT + 8 && x <= LEFT + WIDTH - 8 && y >= top && y <= top + 27;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
