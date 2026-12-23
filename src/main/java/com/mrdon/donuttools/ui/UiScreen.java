package com.mrdon.donuttools.ui;

import com.mrdon.donuttools.SafetyConfig;
import com.mrdon.donuttools.games.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Small immediate-mode UI toolkit: frame-rate independent easing, hover/press animation,
 * click ripples, rounded widgets and a floating-particle backdrop.
 */
abstract class UiScreen extends Screen {
    protected record Hit(int x, int y, int w, int h, int cx1, int cy1, int cx2, int cy2, Runnable run) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h
                    && px >= cx1 && px < cx2 && py >= cy1 && py < cy2;
        }
    }

    private static final float RIPPLE_TIME = 0.55f;

    protected final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> anims = new HashMap<>();
    private final List<float[]> ripples = new ArrayList<>();
    private final float[][] particles = new float[46][5];

    protected GuiCanvas cv;
    protected float dt, time;
    protected int mx, my;
    protected int cx1, cy1, cx2 = 100000, cy2 = 100000;
    private long lastNs;

    protected UiScreen(Component title) {
        super(title);
        Random r = new Random(11);
        for (float[] p : particles) {
            p[0] = r.nextFloat();
            p[1] = r.nextFloat();
            p[2] = 0.012f + r.nextFloat() * 0.03f;
            p[3] = 1 + r.nextInt(3);
            p[4] = r.nextFloat() * 6.28f;
        }
    }

    protected abstract void draw(GuiCanvas c, int mouseX, int mouseY);

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int a, int b, float c) {
        // custom backdrop is drawn in draw()
    }

    @Override
    public final void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        long now = System.nanoTime();
        if (lastNs == 0) lastNs = now;
        dt = Math.min(0.1f, (now - lastNs) / 1e9f);
        lastNs = now;
        time += dt;
        mx = mouseX;
        my = mouseY;
        hits.clear();
        cx1 = cy1 = 0;
        cx2 = cy2 = 100000;
        cv = new GuiCanvas(g, this.font);
        draw(cv, mouseX, mouseY);
        drawRipples();
        super.extractRenderState(g, mouseX, mouseY, partial);
    }

    // ------------------------------------------------------------ helpers

    protected final float anim(String id, float target, float rate, float init) {
        float cur = anims.getOrDefault(id, init);
        cur += (target - cur) * (1f - (float) Math.exp(-rate * dt));
        if (Math.abs(target - cur) < 0.002f) cur = target;
        anims.put(id, cur);
        return cur;
    }

    protected final boolean inside(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h && mx >= cx1 && mx < cx2 && my >= cy1 && my < cy2;
    }

    protected final void clip(int x1, int y1, int x2, int y2) {
        cx1 = x1;
        cy1 = y1;
        cx2 = x2;
        cy2 = y2;
        cv.scissor(x1, y1, x2, y2);
    }

    protected final void unclip() {
        cx1 = cy1 = 0;
        cx2 = cy2 = 100000;
        cv.unscissor();
    }

    protected final void addHit(int x, int y, int w, int h, Runnable run) {
        hits.add(new Hit(x, y, w, h, cx1, cy1, cx2, cy2, run));
    }

    // ------------------------------------------------------------ widgets

    protected final void card(int x, int y, int w, int h) {
        cv.round(x, y + 1, w, h, 7, 0x40000000);
        cv.round(x, y, w, h, 7, Theme.CARD);
    }

    protected final void button(String id, String label, int x, int y, int w, int h,
                                boolean primary, boolean enabled, Runnable action) {
        boolean hov = enabled && inside(x, y, w, h);
        float hv = anim("h:" + id, hov ? 1 : 0, 16, 0);
        int base = primary ? Theme.accent() : 0xFF2B3347;
        int col = enabled ? Gfx.mix(base, 0xFFFFFFFF, 0.14f * hv) : 0xFF232834;
        int lift = Math.round(hv * 1.5f);
        cv.round(x, y + 2, w, h, 6, 0x55000000);
        cv.round(x, y - lift, w, h, 6, col);
        if (enabled) cv.gradient(x + 4, y - lift + 1, x + w - 4, y - lift + h / 2, 0x26FFFFFF, 0x00FFFFFF);
        int tc = !enabled ? 0xFF5B6475 : primary ? Gfx.textOn(base) : Theme.TEXT;
        cv.textCentered(label, x + w / 2, y - lift + (h - cv.lineHeight()) / 2 + 1, tc);
        if (enabled) addHit(x, y, w, h, action);
    }

    protected final void chip(String id, String label, int x, int y, int w, int h, boolean selected, Runnable action) {
        boolean hov = inside(x, y, w, h);
        float hv = anim("h:" + id, hov ? 1 : 0, 16, 0);
        float sel = anim("s:" + id, selected ? 1 : 0, 14, selected ? 1 : 0);
        int base = Gfx.mix(Gfx.mix(0xFF2B3347, 0xFF3A445C, hv), Theme.accent(), sel);
        cv.round(x, y, w, h, Math.min(8, h / 2), base);
        cv.textCentered(label, x + w / 2, y + (h - cv.lineHeight()) / 2 + 1,
                Gfx.mix(Theme.TEXT, Gfx.textOn(Theme.accent()), sel));
        addHit(x, y, w, h, action);
    }

    protected final void toggle(String id, int x, int y, boolean value, Runnable action) {
        int w = 30, h = 14;
        boolean hov = inside(x, y, w, h);
        float v = anim("t:" + id, value ? 1 : 0, 16, value ? 1 : 0);
        float hv = anim("h:" + id, hov ? 1 : 0, 16, 0);
        int track = Gfx.mix(0xFF39425A, Theme.accent(), v);
        cv.round(x, y, w, h, 7, Gfx.mix(track, 0xFFFFFFFF, 0.08f * hv));
        int kx = x + 2 + Math.round(v * (w - h));
        cv.circle(kx + (h - 4) / 2, y + h / 2, (h - 4) / 2 + (hov ? 1 : 0), 0xFFFFFFFF);
        addHit(x, y, w, h, action);
    }

    protected final void field(int x, int y, int w, int h, boolean focused, boolean invalid) {
        cv.round(x, y, w, h, 4, Theme.FIELD);
        if (invalid) cv.outline(x, y, w, h, Gfx.alpha(Gfx.RED, 0.9f));
        else if (focused) cv.outline(x, y, w, h, Gfx.alpha(Theme.accent(), 0.95f));
    }

    // ------------------------------------------------------------ backdrop & ripples

    protected final void drawBackdrop(float open) {
        cv.fill(0, 0, width, height, Gfx.alpha(0xFF05070B, 0.66f * open));
        cv.gradient(0, 0, width, height * 2 / 3, Gfx.alpha(Theme.accent2(), 0.20f * open), 0x00000000);
        cv.gradient(0, height / 2, width, height, 0x00000000, Gfx.alpha(Theme.accent(), 0.10f * open));
        if (!SafetyConfig.particles) return;
        for (float[] p : particles) {
            float yy = (p[1] - time * p[2]) % 1f;
            if (yy < 0) yy += 1f;
            float xx = p[0] * width + (float) Math.sin(time * 0.6f + p[4]) * 12f;
            float tw = 0.5f + 0.5f * (float) Math.sin(time * 1.4f + p[4]);
            int s = (int) p[3];
            cv.rect(Math.round(xx), Math.round(yy * height), s, s, Gfx.alpha(0xFFFFFFFF, (0.07f + 0.16f * tw) * open));
        }
    }

    private void drawRipples() {
        for (int i = ripples.size() - 1; i >= 0; i--) {
            float[] r = ripples.get(i);
            r[2] += dt;
            if (r[2] >= RIPPLE_TIME) {
                ripples.remove(i);
                continue;
            }
            float t = r[2] / RIPPLE_TIME;
            int rad = Math.round(Gfx.outCubic(t) * Math.max(r[5], r[6]) * 0.95f) + 2;
            int x = (int) r[3], y = (int) r[4], w = (int) r[5], h = (int) r[6];
            cv.scissor(x, y, x + w, y + h);
            cv.circle((int) r[0], (int) r[1], rad, Gfx.alpha(0xFFFFFFFF, 0.26f * (1f - t)));
            cv.unscissor();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        if (button == 0) {
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit h = hits.get(i);
                if (h.contains(mouseX, mouseY)) {
                    Minecraft.getInstance().getSoundManager()
                            .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    ripples.add(new float[]{(float) mouseX, (float) mouseY, 0, h.x(), h.y(), h.w(), h.h()});
                    setFocused(null);
                    h.run().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
