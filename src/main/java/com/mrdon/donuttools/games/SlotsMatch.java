package com.mrdon.donuttools.games;

import java.util.*;

public final class SlotsMatch extends Match {
    private static final float[] DUR = {2.6f, 3.6f, 4.6f};

    private final String champ;
    private final List<List<String>> reels = new ArrayList<>();
    private final float[] total = new float[3];
    private float endT;

    public SlotsMatch(List<String> p, Random r) {
        super(p, r);
        champ = players.get(rnd.nextInt(players.size()));
        for (int i = 0; i < 3; i++) {
            List<String> reel = new ArrayList<>(players);
            Collections.shuffle(reel, rnd);
            while (reel.size() < 6) reel.addAll(players);
            reels.add(reel);
            int idx = reel.indexOf(champ);
            float t = idx + reel.size() * 2;
            while (t < 22 + i * 9) t += reel.size();
            total[i] = t;
        }
        say("Pull the lever!");
    }

    @Override
    protected void step(float dt) {
        if (time >= DUR[2]) {
            if (endT == 0) say("JACKPOT! " + champ);
            endT += dt;
            if (endT > 1.6f) finish(champ);
        }
    }

    @Override
    public String status() {
        return time >= DUR[2] ? champ + " hits the jackpot!" : "Spinning...";
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text("Lucky Slots", x + 8, y + 6, 0xFF4DDB9A);
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);

        int gap = 8, rw = Math.min(120, (w - 16 - gap * 2) / 3);
        int total3 = rw * 3 + gap * 2, rx0 = x + (w - total3) / 2;
        int ry = y + 22, rh = Math.min(h - 40, 120);
        int rowH = Math.max(14, rh / 3);
        rh = rowH * 3;
        c.round(rx0 - 6, ry - 6, total3 + 12, rh + 12, 8, 0xFF2A1F3D);
        for (int i = 0; i < 3; i++) {
            int rx = rx0 + i * (rw + gap);
            c.round(rx, ry, rw, rh, 5, 0xFF0E1116);
            float t = Gfx.clamp01(time / DUR[i]);
            float pos = total[i] * Gfx.outQuint(t);
            boolean stopped = t >= 1f;
            List<String> reel = reels.get(i);
            int base = (int) Math.floor(pos);
            float frac = pos - base;
            c.scissor(rx, ry, rx + rw, ry + rh);
            for (int d = -2; d <= 2; d++) {
                String nm = reel.get(Math.floorMod(base + d, reel.size()));
                float yy = ry + rh / 2f - rowH / 2f + (d - frac) * rowH;
                float dist = Math.abs((yy + rowH / 2f) - (ry + rh / 2f)) / rowH;
                float a = Gfx.clamp01(1.15f - dist * 0.8f);
                boolean center = stopped && d == 0;
                c.textCentered(c.fit(nm, rw - 8), rx + rw / 2, Math.round(yy + (rowH - c.lineHeight()) / 2f),
                        center ? Gfx.GOLD : Gfx.alpha(Gfx.WHITE, a));
            }
            c.unscissor();
            c.gradient(rx, ry, rx + rw, ry + rowH, 0xAA0E1116, 0x000E1116);
            c.gradient(rx, ry + rh - rowH, rx + rw, ry + rh, 0x000E1116, 0xAA0E1116);
            c.outline(rx, ry + rowH, rw, rowH, stopped ? Gfx.alpha(Gfx.GOLD, 0.9f) : 0x55FFFFFF);
        }
        if (time >= DUR[2]) {
            float s = Gfx.outBack((time - DUR[2]) / 0.5f);
            c.textScaled(champ, x + w / 2f, ry + rh + 20, 1.0f + 0.4f * s, Gfx.GOLD);
        }
    }
}
