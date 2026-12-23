package com.mrdon.donuttools.games;

import java.util.*;

public final class PlinkoMatch extends Match {
    private static final int ROWS = 8;
    private static final int[] SCORES = {40, 12, 5, 3, 2, 3, 5, 12, 40};
    private static final float FALL = ROWS * 0.16f + 0.2f;

    private final int n;
    private final int[][] pre;
    private final int[] slot, score;
    private final float[] start, tie;
    private final boolean[] landedFlag;
    private int landed;
    private float endT;
    private String champ;

    public PlinkoMatch(List<String> p, Random r) {
        super(p, r);
        n = players.size();
        pre = new int[n][ROWS + 1];
        slot = new int[n];
        score = new int[n];
        start = new float[n];
        tie = new float[n];
        landedFlag = new boolean[n];
        float gap = Math.max(0.12f, Math.min(0.6f, 14f / n));
        for (int i = 0; i < n; i++) {
            for (int rr = 0; rr < ROWS; rr++) pre[i][rr + 1] = pre[i][rr] + (rnd.nextBoolean() ? 1 : 0);
            slot[i] = pre[i][ROWS];
            start[i] = 0.4f + i * gap;
            tie[i] = rnd.nextFloat();
        }
    }

    @Override
    protected void step(float dt) {
        while (landed < n && time >= start[landed] + FALL) {
            score[landed] = SCORES[slot[landed]];
            landedFlag[landed] = true;
            if (score[landed] >= 12) say(players.get(landed) + " hit the " + score[landed] + " slot!");
            landed++;
        }
        if (landed == n) {
            if (champ == null) {
                int best = 0;
                for (int i = 1; i < n; i++)
                    if (score[i] > score[best] || (score[i] == score[best] && tie[i] > tie[best])) best = i;
                champ = players.get(best);
                say(champ + " wins with " + score[best] + " points!");
            }
            endT += dt;
            if (endT > 1.4f) finish(champ);
        }
    }

    @Override
    public String status() {
        if (champ != null) return champ + " wins!";
        return "Balls landed: " + landed + "/" + n;
    }

    private float offset(int i, float u) {
        float rp = Gfx.clamp01(u) * ROWS;
        int r0 = Math.min(ROWS - 1, (int) rp);
        float f = Gfx.inOutCubic(rp - r0);
        float o0 = pre[i][r0] - r0 / 2f, o1 = pre[i][r0 + 1] - (r0 + 1) / 2f;
        return Gfx.lerp(o0, o1, f);
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text("Plinko", x + 8, y + 6, 0xFF4DDB9A);
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);

        int bw = Math.min(w * 62 / 100, 260), bx = x + 10, top = y + 24, bh = h - 24 - 30;
        float sp = bw / (float) (ROWS + 2);
        float rowH = bh / (float) (ROWS + 1);
        float cx = bx + bw / 2f;
        for (int r = 0; r < ROWS; r++)
            for (int k = 0; k < r + 2; k++) {
                int px = Math.round(cx + (k - (r + 1) / 2f) * sp), py = Math.round(top + (r + 0.5f) * rowH);
                c.circle(px, py, 2, 0xFF8791A3);
            }
        int sy = top + bh + 2;
        int[] count = new int[ROWS + 1];
        for (int j = 0; j <= ROWS; j++) {
            int sx = Math.round(cx + (j - ROWS / 2f) * sp - sp / 2f + 1);
            int col = SCORES[j] >= 12 ? 0xFFFFD35A : SCORES[j] >= 5 ? 0xFF4DDB9A : 0xFF3A4252;
            c.round(sx, sy, Math.round(sp) - 2, 22, 3, Gfx.alpha(col, 0.55f));
            c.textCentered(String.valueOf(SCORES[j]), sx + Math.round(sp) / 2 - 1, sy + 7, Gfx.WHITE);
        }
        for (int i = 0; i < n; i++) {
            if (time < start[i]) continue;
            float u = (time - start[i]) / FALL;
            int col = Gfx.playerColor(players.get(i));
            if (u >= 1f) {
                int j = slot[i], k = count[j]++;
                int px = Math.round(cx + (j - ROWS / 2f) * sp) - 2 + (k % 3) * 3 - 3;
                c.circle(px + 2, sy - 3 - (k / 3) * 4, 2, col);
            } else {
                float rp = u * ROWS;
                float bounce = (float) Math.abs(Math.sin((rp - (int) rp) * Math.PI)) * 3f;
                int px = Math.round(cx + offset(i, u) * sp), py = Math.round(top + u * bh - bounce);
                c.circle(px, py, 3, col);
            }
        }
        // leaderboard
        int lx = bx + bw + 14, lw = x + w - lx - 8;
        if (lw > 60) {
            c.text("Top scores", lx, top, Gfx.GOLD);
            Integer[] o = new Integer[n];
            for (int i = 0; i < n; i++) o[i] = i;
            Arrays.sort(o, (p, q) -> score[q] != score[p] ? score[q] - score[p] : Float.compare(tie[q], tie[p]));
            int line = 0;
            for (int r = 0; r < n && line < Math.max(1, (bh - 4) / 11); r++) {
                int i = o[r];
                if (!landedFlag[i]) continue;
                int yy = top + 12 + line * 11;
                c.text(c.fit(players.get(i), lw - 26), lx, yy, line == 0 ? Gfx.WHITE : Gfx.MUTED);
                String sc = String.valueOf(score[i]);
                c.text(sc, lx + lw - c.textWidth(sc), yy, Gfx.GREEN);
                line++;
            }
        }
    }
}
