package com.mrdon.dtgames.games;

/** Tiny drawing surface so every mini game can be simulated and tested without Minecraft. */
public interface Canvas {
    /** Draws the real skin head of an online player; false when there is none. */
    default boolean skin(String name, int x, int y, int size) { return false; }

    void fill(int x1, int y1, int x2, int y2, int argb);
    void gradient(int x1, int y1, int x2, int y2, int topArgb, int bottomArgb);
    void text(String s, int x, int y, int argb);
    /** Draws text centred on (cx, cy) with the given scale. */
    void textScaled(String s, float cx, float cy, float scale, int argb);
    int textWidth(String s);
    int lineHeight();
    void scissor(int x1, int y1, int x2, int y2);
    void unscissor();

    default void rect(int x, int y, int w, int h, int argb) {
        fill(x, y, x + w, y + h, argb);
    }

    default void outline(int x, int y, int w, int h, int argb) {
        fill(x, y, x + w, y + 1, argb);
        fill(x, y + h - 1, x + w, y + h, argb);
        fill(x, y + 1, x + 1, y + h - 1, argb);
        fill(x + w - 1, y + 1, x + w, y + h - 1, argb);
    }

    default void round(int x, int y, int w, int h, int r, int argb) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            fill(x, y, x + w, y + h, argb);
            return;
        }
        fill(x, y + r, x + w, y + h - r, argb);
        for (int k = 0; k < r; k++) {
            double dy = r - k - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            fill(x + inset, y + k, x + w - inset, y + k + 1, argb);
            fill(x + inset, y + h - 1 - k, x + w - inset, y + h - k, argb);
        }
    }

    default void circle(int cx, int cy, int r, int argb) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, argb);
        }
    }

    default void textCentered(String s, int cx, int y, int argb) {
        text(s, cx - textWidth(s) / 2, y, argb);
    }

    default String fit(String s, int maxW) {
        if (s == null) return "";
        if (textWidth(s) <= maxW) return s;
        if (maxW <= textWidth("..")) return "";
        int e = s.length();
        while (e > 1 && textWidth(s.substring(0, e) + "..") > maxW) e--;
        return s.substring(0, e) + "..";
    }
}
