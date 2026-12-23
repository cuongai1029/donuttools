package com.mrdon.dtgames.games;

public final class Scenery {
    private Scenery() {}

    /** Blocky sky, clouds, hills and grass. */
    public static void world(Canvas c, int x, int y, int w, int h) {
        int ground = y + h * 62 / 100;
        c.gradient(x, y, x + w, ground, 0xFF4E8FE0, 0xFFAFD8FF);
        c.rect(x + w - 40, y + 24, 18, 18, 0xFFFFE680);
        for (int i = 0; i < 4; i++) {
            int cx = x + (i * w / 4 + 20) % Math.max(1, w - 60), cy = y + 22 + (i % 2) * 18;
            c.rect(cx, cy, 44, 9, 0xDDFFFFFF);
            c.rect(cx + 9, cy - 6, 24, 6, 0xDDFFFFFF);
        }
        for (int i = 0; i * 16 < w; i++) {
            int tall = 12 + ((i * 7) % 5) * 6;
            c.rect(x + i * 16, ground - tall, Math.min(16, w - i * 16), tall, 0xFF4F8F55);
        }
        c.rect(x, ground, w, y + h - ground, 0xFF8A5A36);
        c.rect(x, ground, w, 7, 0xFF62B64A);
        for (int i = 0; i < w / 9; i++) {
            c.rect(x + (i * 37) % Math.max(1, w - 4), ground + 12 + (i * 13) % Math.max(1, y + h - ground - 16), 4, 3, 0xFF6F4528);
        }
        c.rect(x, y, w, 18, 0x99101420);
    }

    /** A standing character; (x, feet) is the bottom centre. stride: -1..1, lean in pixels. */
    public static void body(Canvas c, String name, int x, int feet, int s, float stride, int lean) {
        int shirt = Gfx.playerColor(name), leg = Math.round(stride * s / 6f);
        int hip = feet - s * 5 / 8, neck = hip - s * 6 / 8;
        c.fill(x - s / 4 + leg, hip, x + leg, feet, 0xFF2F3A78);
        c.fill(x - leg, hip, x + s / 4 - leg, feet, 0xFF26305F);
        c.fill(x - s / 4 + lean / 2, neck, x + s / 4 + lean / 2, hip, shirt);
        c.fill(x - s * 3 / 8 + lean, neck + 2, x + s * 3 / 8 + lean, neck + 2 + Math.max(2, s / 6), Gfx.shade(shirt, 0.75f));
        Sprites.face(c, name, x - s / 2 + lean, neck - s, s);
    }

    /** TNT style burst, t runs from 0 to 1. */
    public static void boom(Canvas c, int x, int y, float t) {
        if (t < 0 || t >= 1) return;
        float a = 1 - t;
        if (t < 0.15f) c.circle(x, y, 8 + Math.round(t * 120), 0xCCFFFFFF);
        for (int i = 0; i < 28; i++) {
            double ang = i * 2.39996;
            float d = (10 + (i * 7) % 34) * Gfx.outCubic(t);
            int px = x + (int) (Math.cos(ang) * d), py = y + (int) (Math.sin(ang) * d - t * 14);
            int s = 3 + i % 5;
            int col = i % 3 == 0 ? 0xFFFF8A2A : i % 3 == 1 ? 0xFFFFD84D : 0xFFD8D8D8;
            c.rect(px - s / 2, py - s / 2, s, s, Gfx.alpha(col, a));
        }
    }
}
