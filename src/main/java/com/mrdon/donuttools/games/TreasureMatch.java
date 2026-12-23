package com.mrdon.donuttools.games;

import java.util.*;

public final class TreasureMatch extends Match {
    private final int n, g, treasure;
    private final int[] tile;
    private final float[] tie;
    private final float gap, revealEnd;
    private final int best;
    private float endT;

    public TreasureMatch(List<String> p, Random r) {
        super(p, r);
        n = players.size();
        g = Math.max(4, Math.min(10, (int) Math.ceil(Math.sqrt(n * 2.0))));
        treasure = rnd.nextInt(g * g);
        List<Integer> pool = new ArrayList<>();
        for (int i = 0; i < g * g; i++) pool.add(i);
        Collections.shuffle(pool, rnd);
        tile = new int[n];
        tie = new float[n];
        int b = 0;
        for (int i = 0; i < n; i++) {
            tile[i] = i < pool.size() ? pool.get(i) : rnd.nextInt(g * g);
            tie[i] = rnd.nextFloat();
            if (cmp(i, b) < 0) b = i;
        }
        best = b;
        gap = Math.max(0.15f, Math.min(0.6f, 10f / n));
        revealEnd = 0.5f + n * gap;
    }

    private int manhattan(int t) {
        return Math.abs(t % g - treasure % g) + Math.abs(t / g - treasure / g);
    }

    private int euclid(int t) {
        int dx = t % g - treasure % g, dy = t / g - treasure / g;
        return dx * dx + dy * dy;
    }

    private int cmp(int i, int j) {
        int d = manhattan(tile[i]) - manhattan(tile[j]);
        if (d != 0) return d;
        d = euclid(tile[i]) - euclid(tile[j]);
        if (d != 0) return d;
        return Float.compare(tie[j], tie[i]);
    }

    @Override
    protected void step(float dt) {
        if (time >= revealEnd + 1.2f) {
            if (endT == 0) say(players.get(best) + (manhattan(tile[best]) == 0 ? " found the treasure!" : " dug closest to the treasure"));
            endT += dt;
            if (endT > 1.4f) finish(players.get(best));
        }
    }

    @Override
    public String status() {
        if (time >= revealEnd + 1.2f) return players.get(best) + " wins!";
        return time >= revealEnd ? "Where was the treasure?" : "Digging: " + Math.min(n, Math.max(0, (int) ((time - 0.5f) / gap) + 1)) + "/" + n;
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text("Treasure Hunt", x + 8, y + 6, 0xFF4DDB9A);
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);

        int side = Math.min(h - 28, w * 55 / 100);
        int cell = Math.max(8, side / g);
        side = cell * g;
        int gx = x + 10, gy = y + 22;
        boolean reveal = time >= revealEnd;
        for (int t = 0; t < g * g; t++) {
            int tx = gx + (t % g) * cell, ty = gy + (t / g) * cell;
            c.rect(tx, ty, cell - 1, cell - 1, ((t % g) + (t / g)) % 2 == 0 ? 0xFF6B5535 : 0xFF5D4A2E);
        }
        for (int i = 0; i < n; i++) {
            float age = time - (0.5f + i * gap);
            if (age < 0) continue;
            int tx = gx + (tile[i] % g) * cell, ty = gy + (tile[i] / g) * cell;
            int col = Gfx.playerColor(players.get(i));
            float pop = Gfx.outBack(age / 0.3f);
            int inset = Math.round((1 - Math.min(1f, pop)) * cell / 2f);
            c.round(tx + inset, ty + inset, cell - 1 - inset * 2, cell - 1 - inset * 2, 2, col);
            if (cell >= 14 && age > 0.3f)
                c.textCentered(String.valueOf(manhattan(tile[i])), tx + cell / 2, ty + (cell - c.lineHeight()) / 2 + 1, Gfx.textOn(col));
            if (reveal && i == best) c.outline(tx - 1, ty - 1, cell + 1, cell + 1, Gfx.GOLD);
        }
        if (reveal) {
            int tx = gx + (treasure % g) * cell, ty = gy + (treasure / g) * cell;
            float p = Gfx.outBack((time - revealEnd) / 0.6f);
            int pulse = Math.round((time - revealEnd) % 1f * cell * 1.2f);
            c.outline(tx - pulse / 2, ty - pulse / 2, cell + pulse, cell + pulse, Gfx.alpha(Gfx.GOLD, 1f - pulse / (cell * 1.2f)));
            c.round(tx + 1, ty + 1, cell - 3, cell - 3, 2, Gfx.GOLD);
            c.textScaled("X", tx + cell / 2f, ty + cell / 2f, Math.max(0.6f, p * 0.9f), 0xFF6A4A00);
        }
        int lx = gx + side + 14, lw = x + w - lx - 8;
        if (lw > 60) {
            c.text("Distance = tiles", lx, gy, Gfx.GOLD);
            c.text("from the treasure", lx, gy + 11, Gfx.MUTED);
            int shown = Math.max(0, Math.min(n, (int) ((time - 0.5f) / gap) + 1));
            List<Integer> idx = new ArrayList<>();
            for (int i = 0; i < shown; i++) idx.add(i);
            idx.sort(reveal ? (p, q) -> cmp(p, q) : (p, q) -> Integer.compare(q, p));
            int rows = Math.max(1, (side - 30) / 11);
            for (int r = 0; r < idx.size() && r < rows; r++) {
                int i = idx.get(r);
                int yy = gy + 26 + r * 11;
                c.text(c.fit(players.get(i), lw - 22), lx, yy, reveal && i == best ? Gfx.GOLD : Gfx.WHITE);
                String d = String.valueOf(manhattan(tile[i]));
                c.text(d, lx + lw - c.textWidth(d), yy, Gfx.GREEN);
            }
        }
    }
}
