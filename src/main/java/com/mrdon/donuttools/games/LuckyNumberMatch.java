package com.mrdon.donuttools.games;

import java.util.*;

public final class LuckyNumberMatch extends Match {
    private final int n, secret;
    private final int[] guess;
    private final float[] tie;
    private final float gap, revealEnd;
    private final int best;
    private float endT;

    public LuckyNumberMatch(List<String> p, Random r) {
        super(p, r);
        n = players.size();
        secret = 1 + rnd.nextInt(100);
        List<Integer> pool = new ArrayList<>();
        for (int i = 1; i <= 100; i++) pool.add(i);
        Collections.shuffle(pool, rnd);
        guess = new int[n];
        tie = new float[n];
        int b = 0;
        for (int i = 0; i < n; i++) {
            guess[i] = i < 100 ? pool.get(i) : 1 + rnd.nextInt(100);
            tie[i] = rnd.nextFloat();
            int di = Math.abs(guess[i] - secret), db = Math.abs(guess[b] - secret);
            if (di < db || (di == db && tie[i] > tie[b])) b = i;
        }
        best = b;
        gap = Math.max(0.12f, Math.min(0.6f, 10f / n));
        revealEnd = 0.5f + n * gap;
    }

    @Override
    protected void step(float dt) {
        if (time >= revealEnd + 1.6f) {
            if (endT == 0) say(players.get(best) + " was closest (" + guess[best] + " vs " + secret + ")");
            endT += dt;
            if (endT > 1.4f) finish(players.get(best));
        }
    }

    @Override
    public String status() {
        if (time >= revealEnd + 1.6f) return players.get(best) + " wins!";
        return time >= revealEnd ? "Revealing the secret number..." : "Guesses in: " + Math.min(n, Math.max(0, (int) ((time - 0.5f) / gap) + 1)) + "/" + n;
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text("Lucky Number (1-100)", x + 8, y + 6, 0xFF4DDB9A);
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);

        int lx = x + 20, lw = w - 40, ly = y + h / 2 + 6;
        c.rect(lx, ly, lw, 3, 0xFF3A4252);
        for (int t = 0; t <= 100; t += 10) {
            int tx = lx + Math.round((t == 0 ? 1 : t - 1) / 99f * lw);
            c.rect(tx, ly - 3, 1, 9, 0xFF5B6578);
            c.textCentered(String.valueOf(t == 0 ? 1 : t), tx, ly + 10, Gfx.MUTED);
        }
        boolean reveal = time >= revealEnd;
        for (int i = 0; i < n; i++) {
            float age = time - (0.5f + i * gap);
            if (age < 0) continue;
            int gx = lx + Math.round((guess[i] - 1) / 99f * lw);
            float drop = Gfx.outCubic(age / 0.3f);
            int row = i % 4;
            int top = ly - 14 - row * 11;
            boolean win = reveal && i == best;
            int col = win ? Gfx.GOLD : Gfx.playerColor(players.get(i));
            c.rect(gx, Math.round(Gfx.lerp(y + 24, top + 4, drop)), 1, Math.round(ly - Gfx.lerp(y + 24, top + 4, drop)), Gfx.alpha(col, 0.7f));
            if (n <= 24 || win) {
                String label = c.fit(players.get(i), 52);
                int tw = c.textWidth(label);
                int tx = Math.max(x + 2, Math.min(x + w - tw - 2, gx - tw / 2));
                c.text(label, tx, Math.round(Gfx.lerp(y + 24, top - 4, drop)), Gfx.alpha(col, drop));
            }
            c.circle(gx, ly + 1, 2, col);
        }
        if (reveal) {
            float s = Gfx.outBack((time - revealEnd) / 1.0f);
            int sx = lx + Math.round((secret - 1) / 99f * lw);
            c.rect(sx - 1, ly - 40, 3, 46, Gfx.GREEN);
            c.textScaled(String.valueOf(secret), sx, ly - 50, 1.6f * Math.max(0.2f, s), Gfx.GREEN);
        } else {
            c.textScaled("?", x + w / 2f, y + 34, 2f, Gfx.MUTED);
        }
    }
}
