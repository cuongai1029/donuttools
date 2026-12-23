package com.mrdon.donuttools.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class TugMatch extends Match {
    private static final int RED = 0xFFE5604D, BLUE = 0xFF4D8DE5;

    private final List<String> a = new ArrayList<>(), b = new ArrayList<>();
    private float pos, surgeA = 1, surgeB = 1, tgtA = 1, tgtB = 1, surgeT, endT;
    private String mvp;
    private boolean aWon;

    public TugMatch(List<String> p, Random r) {
        super(p, r);
        List<String> s = new ArrayList<>(players);
        Collections.shuffle(s, rnd);
        for (int i = 0; i < s.size(); i++) (i % 2 == 0 ? a : b).add(s.get(i));
        say("Team RED (" + a.size() + ") vs Team BLUE (" + b.size() + ")");
    }

    @Override
    protected void step(float dt) {
        if (mvp != null) {
            endT += dt;
            if (endT > 1.6f) finish(mvp);
            return;
        }
        surgeT -= dt;
        if (surgeT <= 0) {
            surgeT = 0.5f + rnd.nextFloat() * 0.7f;
            float n = a.size() + b.size();
            tgtA = (0.3f + rnd.nextFloat()) * (2f * a.size() / n);
            tgtB = (0.3f + rnd.nextFloat()) * (2f * b.size() / n);
            if (rnd.nextInt(5) == 0) say((rnd.nextBoolean() ? "RED" : "BLUE") + " team surges!");
        }
        float k = 1f - (float) Math.exp(-4f * dt);
        surgeA += (tgtA - surgeA) * k;
        surgeB += (tgtB - surgeB) * k;
        pos += (surgeB - surgeA) * 0.30f * dt;
        if (time > 7f) pos += Math.signum(pos) * 0.015f * (time - 7f) * dt;
        if (pos <= -1f || pos >= 1f) {
            aWon = pos <= -1f;
            List<String> win = aWon ? a : b;
            mvp = win.get(rnd.nextInt(win.size()));
            say("Team " + (aWon ? "RED" : "BLUE") + " wins the tug of war!");
        }
    }

    @Override
    public String winnerNote() {
        return mvp == null ? null : "MVP of Team " + (aWon ? "RED" : "BLUE");
    }

    @Override
    public String status() {
        if (mvp != null) return "Team " + (aWon ? "RED" : "BLUE") + " wins!";
        return Math.abs(pos) < 0.05f ? "Dead even!" : "Team " + (pos < 0 ? "RED" : "BLUE") + " is winning";
    }

    private void team(Canvas c, List<String> t, int x, int y, int w, int h, int col, String title) {
        c.round(x, y, w, h, 5, Gfx.alpha(col, 0.16f));
        c.text(title + " (" + t.size() + ")", x + 6, y + 5, col);
        int rows = Math.max(1, (h - 20) / 12);
        for (int i = 0; i < t.size() && i < rows; i++) {
            if (i == rows - 1 && t.size() > rows) {
                c.text("+" + (t.size() - rows + 1) + " more", x + 6, y + 18 + i * 12, Gfx.MUTED);
                break;
            }
            String nm = c.fit(t.get(i), w - 16);
            int jit = Math.round((float) Math.sin(time * 14 + i) * 1.2f);
            c.rect(x + 5 + jit, y + 19 + i * 12, 4, 8, Gfx.playerColor(t.get(i)));
            c.text(nm, x + 12 + jit, y + 18 + i * 12, Gfx.WHITE);
        }
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text("Tug of War", x + 8, y + 6, 0xFFE5604D);
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);

        int sideW = Math.max(70, w * 27 / 100);
        int top = y + 20, ah = h - 26 - 3 * (c.lineHeight() + 1) - 4;
        team(c, a, x + 6, top, sideW, ah, RED, "RED");
        team(c, b, x + w - 6 - sideW, top, sideW, ah, BLUE, "BLUE");

        int ax = x + 12 + sideW, aw = w - 24 - 2 * sideW, cy = top + ah / 2;
        c.round(ax, cy - 22, aw, 44, 6, 0xFF1B212B);
        c.rect(ax, cy - 22, aw / 7, 44, Gfx.alpha(RED, 0.20f));
        c.rect(ax + aw - aw / 7, cy - 22, aw / 7, 44, Gfx.alpha(BLUE, 0.20f));
        c.rect(ax + aw / 2, cy - 22, 1, 44, 0x55FFFFFF);
        int shift = Math.round(pos * (aw / 2f - 14));
        int off = Math.floorMod(Math.round(-pos * 80f), 8);
        for (int rx = ax + 4 - off; rx < ax + aw - 4; rx += 8) {
            int x1 = Math.max(rx, ax + 4), x2 = Math.min(rx + 5, ax + aw - 4);
            if (x2 > x1) c.rect(x1, cy - 1, x2 - x1, 3, (rx / 8) % 2 == 0 ? 0xFFC9A66B : 0xFFA88852);
        }
        int kx = ax + aw / 2 + shift;
        c.round(kx - 6, cy - 9, 12, 18, 3, Gfx.GOLD);
        c.rect(kx - 1, cy - 20, 2, 12, 0xFFFFFFFF);
        c.rect(kx + 1, cy - 20, 7, 5, Gfx.RED);
        drawLog(c, x + 8, y + h - 3 * (c.lineHeight() + 1) - 3, w - 16, 3);
    }
}
