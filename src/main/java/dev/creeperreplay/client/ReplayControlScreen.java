package dev.creeperreplay.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ReplayControlScreen extends Screen {
    private static final int LEFT = 14;
    private static final int TOP = 28;
    private static final int WIDTH = 190;

    public ReplayControlScreen() {
        super(Component.literal("CreeperReplay"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Deliberately do not draw a dim background: the world remains visible behind the panel.
        graphics.fill(LEFT, TOP, LEFT + WIDTH, TOP + 220, 0xE8171822);
        graphics.fill(LEFT, TOP, LEFT + WIDTH, TOP + 28, 0xFF25283A);
        graphics.drawString(font, "CREEPERREPLAY", LEFT + 10, TOP + 10, 0xFFF0F0FF, false);

        drawButton(graphics, "Start recording", TOP + 42, 0xFF285C45, mouseX, mouseY);
        String pauseLabel = ReplayManager.state() == ReplayManager.State.PAUSED ? "Resume" : "Pause";
        drawButton(graphics, pauseLabel, TOP + 78, 0xFF42445C, mouseX, mouseY);
        drawButton(graphics, "Stop & save", TOP + 114, 0xFF653B43, mouseX, mouseY);

        graphics.drawString(font, "Camera path", LEFT + 10, TOP + 160, 0xFFB9BCD0, false);
        graphics.drawString(font, "Motion: " + (ReplayManager.smoothCamera() ? "Smooth" : "Instant"),
                LEFT + 10, TOP + 178, 0xFFE7E8F4, false);
        graphics.drawString(font, "Samples: " + ReplayManager.frameCount(), LEFT + 10, TOP + 196,
                0xFF9EA2B8, false);
        graphics.drawString(font, ReplayManager.lastSaved(), LEFT + 10, TOP + 208,
                0xFF9EA2B8, false);
        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawButton(GuiGraphics graphics, String label, int y, int color, int mouseX, int mouseY) {
        boolean hovered = mouseX >= LEFT + 8 && mouseX <= LEFT + WIDTH - 8
                && mouseY >= y && mouseY <= y + 27;
        graphics.fill(LEFT + 8, y, LEFT + WIDTH - 8, y + 27, hovered ? 0xFF777B9A : color);
        graphics.drawCenteredString(font, label, LEFT + WIDTH / 2, y + 9, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (inside(mouseX, mouseY, TOP + 42)) ReplayManager.start();
        else if (inside(mouseX, mouseY, TOP + 78)) ReplayManager.togglePause();
        else if (inside(mouseX, mouseY, TOP + 114)) ReplayManager.stop(Minecraft.getInstance());
        else if (mouseX >= LEFT + 8 && mouseX <= LEFT + WIDTH - 8
                && mouseY >= TOP + 172 && mouseY <= TOP + 194) ReplayManager.toggleSmoothCamera();
        else return super.mouseClicked(mouseX, mouseY, button);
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
