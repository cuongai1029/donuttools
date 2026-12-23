package com.mrdon.dtgames.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Run around the chairs, rush to sit when the music stops, the one left standing explodes. */
public final class ChairsMatch extends Match {
    private static final float SIT = 1.1f, BOOM = 1.6f;
    private final List<String> alive;
    private float t, walk, spin;
    private int phase; // 0 walking, 1 rushing to chairs, 2 explosion
    private String out;

    public ChairsMatch(List<String> p, Random r) {
        super(p, r);
        alive = new ArrayList<>(players);
        Collections.shuffle(alive, rnd);
        walk = 3f + rnd.nextFloat() * 2f;
    }

    @Override
    protected void step(float dt) {
        t += dt;
        if (phase == 0) {
            spin += dt * 1.6f;
            if (t >= walk) {
                phase = 1;
                t = 0;
                out = alive.get(rnd.nextInt(alive.size()));
                say("The music stops!");
            }
        } else if (phase == 1) {
            if (t >= SIT) {
                phase = 2;
                t = 0;
                say("BOOM! " + out + " is out.");
            }
        } else if (t >= BOOM) {
            alive.remove(out);
            out = null;
            phase = 0;
            t = 0;
            walk = 2f + rnd.nextFloat() * 2.5f;
            if (alive.size() <= 1) finish(alive.get(0));
        }
    }

    @Override
    public String status() {
        return phase == 0 ? "Music playing... " + alive.size() + " left" : phase == 1 ? "SIT DOWN!" : out + " is out!";
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text("Musical Chairs", x + 8, y + 5, Gfx.GOLD);
        c.text(c.fit(status(), w / 2), x + w - 8 - c.textWidth(c.fit(status(), w / 2)), y + 5, Gfx.WHITE);
        int cx = x + w / 2, cy = y + h * 62 / 100, rx = w * 36 / 100, ry = h * 24 / 100;
        int n = alive.size(), chairs = Math.max(1, n - 1);
        int s = Math.max(8, Math.min(18, h / 11 - n / 12));
        for (int i = 0; i < chairs; i++) {
            double a = i * Math.PI * 2 / chairs;
            int px = cx + (int) (Math.cos(a) * rx * 0.5), py = cy + (int) (Math.sin(a) * ry * 0.5);
            c.fill(px - s / 2, py - s, px - s / 2 + 3, py + s / 2, 0xFF6B4226);
            c.fill(px - s / 2, py, px + s / 2, py + 3, 0xFFC0392B);
            c.fill(px + s / 2 - 3, py, px + s / 2, py + s / 2, 0xFF6B4226);
        }
        int seat = 0;
        float k = phase == 0 ? 0 : phase == 1 ? Gfx.inOutCubic(t / SIT) : 1;
        for (int i = 0; i < n; i++) {
            String name = alive.get(i);
            double a = spin + i * Math.PI * 2 / n;
            float px = cx + (float) Math.cos(a) * rx, py = cy + (float) Math.sin(a) * ry;
            if (!name.equals(out)) {
                double b = seat++ * Math.PI * 2 / chairs;
                px = Gfx.lerp(px, cx + (float) Math.cos(b) * rx * 0.5f, k);
                py = Gfx.lerp(py, cy + (float) Math.sin(b) * ry * 0.5f, k);
            }
            if (phase == 2 && name.equals(out)) {
                Scenery.boom(c, (int) px, (int) py - s, t / BOOM);
                continue;
            }
            float stride = phase == 2 ? 0 : (float) Math.sin(time * 12f + i);
            Scenery.body(c, name, (int) px, (int) py + (phase == 0 ? 0 : 2), s, stride, 0);
        }
        if (phase == 0) {
            for (int i = 0; i < 5; i++) {
                int nx = cx - 60 + i * 30, ny = y + 30 + (int) (Math.sin(time * 5f + i) * 6);
                c.rect(nx, ny + 8, 5, 4, 0xFF23242B);
                c.rect(nx + 4, ny, 2, 10, 0xFF23242B);
            }
        }
    }
}
