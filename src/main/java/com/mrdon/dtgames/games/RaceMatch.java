package com.mrdon.dtgames.games;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public final class RaceMatch extends Match {
    public record Kind(String title, float base, float accel, float formLo, float formHi,
                       int track, int accent, String hint) {}

    public static final Kind HORSE = new Kind("Horse Race", 0.080f, 0f, 0.50f, 1.50f, 0xFF2F5D3A, 0xFFE3B65B, "Who gallops first?");
    public static final Kind DUCK = new Kind("Duck Derby", 0.090f, 0f, 0.60f, 1.40f, 0xFF1F5F8B, 0xFFFFD84D, "Quack quack, go!");
    public static final Kind ROCKET = new Kind("Rocket Race", 0.030f, 0.0125f, 0.60f, 1.40f, 0xFF1A1F3D, 0xFFFF7A4D, "Accelerating to the finish");
    public static final Kind SNAIL = new Kind("Snail Marathon", 0.052f, 0f, 0.80f, 1.20f, 0xFF4A3B2A, 0xFFB9D98B, "Slow and steady...");

    private final Kind k;
    private final int n;
    private final float[] pos, form, formT;
    private float winAt = -1;
    private String champ;

    public RaceMatch(Kind k, List<String> p, Random r) {
        super(p, r);
        this.k = k;
        n = players.size();
        pos = new float[n];
        form = new float[n];
        formT = new float[n];
        for (int i = 0; i < n; i++) {
            form[i] = k.formLo() + rnd.nextFloat() * (k.formHi() - k.formLo());
            formT[i] = rnd.nextFloat() * 0.8f;
        }
    }

    @Override
    protected void step(float dt) {
        for (int i = 0; i < n; i++) {
            formT[i] -= dt;
            if (formT[i] <= 0) {
                form[i] = k.formLo() + rnd.nextFloat() * (k.formHi() - k.formLo());
                formT[i] = 0.35f + rnd.nextFloat() * 0.8f;
            }
            pos[i] += (k.base() + k.accel() * time) * form[i] * dt;
        }
        if (winAt < 0) {
            int best = -1;
            for (int i = 0; i < n; i++) if (pos[i] >= 1f && (best < 0 || pos[i] > pos[best])) best = i;
            if (best >= 0) {
                winAt = time;
                champ = players.get(best);
                say(champ + " crosses the line first!");
            }
        } else if (time - winAt >= 1.5f) {
            finish(champ);
        }
    }

    private Integer[] order() {
        Integer[] o = new Integer[n];
        for (int i = 0; i < n; i++) o[i] = i;
        Arrays.sort(o, (a, b) -> Float.compare(pos[b], pos[a]));
        return o;
    }

    @Override
    public String status() {
        if (champ != null) return champ + " wins!";
        Integer[] o = order();
        return "Leader: " + players.get(o[0]) + " (" + Math.min(100, Math.round(pos[o[0]] * 100)) + "%)";
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text(k.title(), x + 8, y + 6, k.accent());
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);

        int top = y + 20, areaH = y + h - 6 - top;
        int maxLanes = Math.max(3, areaH / 14);
        int shown = Math.min(n, maxLanes);
        int laneH = Math.max(12, Math.min(24, areaH / shown));
        int trackX = x + 24, trackW = w - 32;
        Integer[] o = order();
        int[] rank = new int[n];
        for (int r = 0; r < n; r++) rank[o[r]] = r + 1;
        boolean fixed = n <= maxLanes;

        for (int lane = 0; lane < shown; lane++) {
            int idx = fixed ? lane : o[lane];
            int ly = top + lane * laneH;
            c.rect(trackX, ly, trackW, laneH - 1, Gfx.shade(k.track(), lane % 2 == 0 ? 1.0f : 0.82f));
            String name = players.get(idx);
            int col = Gfx.playerColor(name);
            int chipW = Math.min(c.textWidth(name) + 24, 96);
            float p = Gfx.clamp01(pos[idx]);
            int cx = trackX + Math.round(p * (trackW - chipW - 26));
            c.gradient(Math.max(trackX, cx - 26), ly + 2, cx, ly + laneH - 3, 0x00000000, Gfx.alpha(col, 0.35f));
            Gfx.chip(c, cx, ly + 1, chipW, laneH - 3, name, col, 1f);
            int bob = champ == null && ((int) (time * 8) + idx) % 2 == 0 ? 1 : 0;
            Sprites.icon(c, k.title().startsWith("Horse") ? "horse" : k.title().startsWith("Duck") ? "duck"
                    : k.title().startsWith("Rocket") ? "rocket" : "snail", cx + chipW + 2, ly + (laneH - (laneH >= 18 ? 16 : 8)) / 2 - bob, laneH >= 18 ? 2 : 1);
            c.text(String.valueOf(rank[idx]), x + 8, ly + (laneH - c.lineHeight()) / 2 + 1,
                    rank[idx] == 1 ? Gfx.GOLD : Gfx.MUTED);
        }
        int fx = trackX + trackW - 5;
        for (int yy = top, i = 0; yy < top + shown * laneH - 1; yy += 4, i++) {
            c.rect(fx, yy, 3, 4, i % 2 == 0 ? 0xFFFFFFFF : 0xFF000000);
        }
        if (!fixed) {
            c.text("+" + (n - shown) + " more", x + 8, y + h - 12, Gfx.MUTED);
        }
    }
}
