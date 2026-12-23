package com.mrdon.dtgames.ui;

import org.joml.Matrix3x2fStack;
import com.mrdon.dtgames.games.Canvas;
import com.mrdon.dtgames.games.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Canvas backed by Minecraft's GuiGraphicsExtractor, with a global alpha multiplier for fades. */
public final class GuiCanvas implements Canvas {
    private final GuiGraphicsExtractor g;
    private final Font font;
    public float alphaMul = 1f;

    public GuiCanvas(GuiGraphicsExtractor g, Font font) {
        this.g = g;
        this.font = font;
    }

    public Matrix3x2fStack pose() { return g.pose(); }

    private int a(int c) {
        return alphaMul >= 0.999f ? c : Gfx.alpha(c, alphaMul);
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        int c = a(argb);
        if (x2 <= x1 || y2 <= y1 || (c >>> 24) == 0) return;
        g.fill(x1, y1, x2, y2, c);
    }

    @Override
    public void gradient(int x1, int y1, int x2, int y2, int top, int bottom) {
        if (x2 <= x1 || y2 <= y1) return;
        g.fillGradient(x1, y1, x2, y2, a(top), a(bottom));
    }

    @Override
    public void text(String s, int x, int y, int argb) {
        int c = a(argb);
        if ((c >>> 24) < 4 || s == null || s.isEmpty()) return;
        g.text(font, s, x, y, c, light(c));
    }

    @Override
    public void textScaled(String s, float cx, float cy, float scale, int argb) {
        int c = a(argb);
        if ((c >>> 24) < 4 || s == null || s.isEmpty() || scale <= 0.01f) return;
        Matrix3x2fStack ps = g.pose();
        ps.pushMatrix();
        ps.translate(cx, cy);
        ps.scale(scale, scale);
        g.text(font, s, -font.width(s) / 2, -font.lineHeight / 2, c, light(c));
        ps.popMatrix();
    }

    private static boolean light(int c) {
        return ((c >> 16) & 0xFF) * 3 + ((c >> 8) & 0xFF) * 6 + (c & 0xFF) > 1100;
    }

    @Override
    public boolean skin(String name, int x, int y, int size) {
        var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
        var info = connection == null ? null : connection.getPlayerInfo(name);
        if (info == null) return false;
        net.minecraft.client.gui.components.PlayerFaceExtractor.extractRenderState(g, info.getSkin(), x, y, size);
        return true;
    }

    @Override
    public int textWidth(String s) { return font.width(s); }

    @Override
    public int lineHeight() { return font.lineHeight; }

    @Override
    public void scissor(int x1, int y1, int x2, int y2) {
        g.enableScissor(x1, y1, Math.max(x1, x2), Math.max(y1, y2));
    }

    @Override
    public void unscissor() { g.disableScissor(); }
}
