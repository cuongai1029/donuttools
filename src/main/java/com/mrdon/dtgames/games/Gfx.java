package com.mrdon.dtgames.games;

import java.util.Locale;

public final class Gfx {
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GOLD = 0xFFFFD35A;
    public static final int RED = 0xFFFF5C5C;
    public static final int GREEN = 0xFF5CE08A;
    public static final int PANEL = 0xFF14181F;
    public static final int MUTED = 0xFF9AA3B2;

    private Gfx() {}

    public static float clamp01(float v) { return v < 0 ? 0 : Math.min(v, 1); }
    public static float lerp(float a, float b, float t) { return a + (b - a) * t; }

    public static float outCubic(float t) { t = clamp01(t); float u = 1 - t; return 1 - u * u * u; }
    public static float outQuint(float t) { t = clamp01(t); float u = 1 - t; return 1 - u * u * u * u * u; }
    public static float inOutCubic(float t) {
        t = clamp01(t);
        return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
    }
    public static float outBack(float t) {
        t = clamp01(t);
        float c1 = 1.70158f, c3 = c1 + 1, u = t - 1;
        return 1 + c3 * u * u * u + c1 * u * u;
    }

    public static int alpha(int argb, float a) {
        int al = Math.round(((argb >>> 24) & 0xFF) * clamp01(a));
        return (al << 24) | (argb & 0xFFFFFF);
    }

    public static int mix(int a, int b, float t) {
        t = clamp01(t);
        int r = 0;
        for (int s = 24; s >= 0; s -= 8) {
            int ca = (a >>> s) & 0xFF, cb = (b >>> s) & 0xFF;
            r |= (Math.round(ca + (cb - ca) * t) & 0xFF) << s;
        }
        return r;
    }

    public static int shade(int argb, float f) {
        int r = Math.min(255, Math.round(((argb >> 16) & 0xFF) * f));
        int g = Math.min(255, Math.round(((argb >> 8) & 0xFF) * f));
        int b = Math.min(255, Math.round((argb & 0xFF) * f));
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    public static int hsv(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        float c = v * s, x = c * (1 - Math.abs((h * 6) % 2 - 1)), m = v - c;
        float r, g, b;
        switch ((int) (h * 6)) {
            case 0: r = c; g = x; b = 0; break;
            case 1: r = x; g = c; b = 0; break;
            case 2: r = 0; g = c; b = x; break;
            case 3: r = 0; g = x; b = c; break;
            case 4: r = x; g = 0; b = c; break;
            default: r = c; g = 0; b = x;
        }
        return 0xFF000000 | (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255);
    }

    public static int playerColor(String name) {
        int hc = name.toLowerCase(Locale.ROOT).hashCode();
        return hsv(Math.floorMod(hc * 31 + 7, 360) / 360f, 0.55f, 0.92f);
    }

    public static int textOn(int bg) {
        float l = 0.299f * ((bg >> 16) & 0xFF) + 0.587f * ((bg >> 8) & 0xFF) + 0.114f * (bg & 0xFF);
        return l > 150 ? 0xFF101418 : 0xFFFFFFFF;
    }

    /** Rounded name tag. */
    public static void chip(Canvas c, int x, int y, int w, int h, String name, int color, float a) {
        c.round(x, y, w, h, Math.min(4, h / 2), alpha(color, a));
        int face = h >= 9 && w >= 30 ? Math.min(h - 2, 14) : 0;
        if (face > 0 && a >= 0.5f) Sprites.face(c, name, x + 2, y + (h - face) / 2, face);
        int used = face > 0 ? face + 2 : 0;
        String s = c.fit(name, w - 6 - used);
        c.text(s, x + used + (w - used - c.textWidth(s)) / 2, y + (h - c.lineHeight()) / 2 + 1, alpha(textOn(color), a));
    }

    public static void panel(Canvas c, int x, int y, int w, int h) {
        c.round(x, y, w, h, 6, PANEL);
    }
}
