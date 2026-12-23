package com.mrdon.dtgames.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class TugMatch extends Match {
    private final List<String> red = new ArrayList<>(), blue = new ArrayList<>();
    private float pos, pull, nextPull, winAt = -1;
    private int side;

    public TugMatch(List<String> p, Random r) {
        super(p, r);
        List<String> all = new ArrayList<>(players);
        Collections.shuffle(all, rnd);
        for (int i = 0; i < all.size(); i++) (i % 2 == 0 ? red : blue).add(all.get(i));
    }

    @Override
    protected void step(float dt) {
        if (winAt >= 0) {
            if (time - winAt > 2f) finish((side < 0 ? red : blue).get(rnd.nextInt((side < 0 ? red : blue).size())));
            return;
        }
        if (time < 2f) return;
        nextPull -= dt;
        if (nextPull <= 0) {
            nextPull = 0.6f;
            pull = (rnd.nextFloat() - 0.5f) * 0.5f;
        }
        // pulls get decisive late in the match
        pos += pull * dt * (1f + time / 10f);
        if (Math.abs(pos) >= 1f) {
            side = pos < 0 ? -1 : 1;
            winAt = time;
            say((side < 0 ? "Red" : "Blue") + " team wins the pull!");
        }
    }

    @Override
    public String status() {
        if (winAt >= 0) return (side < 0 ? "RED" : "BLUE") + " team wins!";
        return time < 2f ? "Get ready..." : "PULL!";
    }

    @Override
    public String winnerNote() {
        return "MVP of the " + (side < 0 ? "Red" : "Blue") + " team";
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text("Tug of War", x + 8, y + 5, Gfx.GOLD);
        int ground = y + h * 62 / 100 + 18, mid = x + w / 2;
        int shift = Math.round(Math.max(-1f, Math.min(1f, pos)) * w * 0.14f);
        int s = Math.max(12, Math.min(22, h / 9));
        // mud pit and centre line
        c.rect(mid - 22, ground - 6, 44, 12, 0xFF4A3220);
        c.rect(mid - 1, ground - 12, 2, 22, 0xFFFFFFFF);
        c.rect(x + 24, ground - s, w - 48, 3, 0xFFD2B48C);
        c.rect(mid + shift - 3, ground - s - 4, 6, 14, 0xFFE5484D);
        team(c, red, -1, mid + shift, ground, s, w);
        team(c, blue, 1, mid + shift, ground, s, w);
        c.text("RED (" + red.size() + ")", x + 8, y + 24, 0xFFFF6B6B);
        c.text("BLUE (" + blue.size() + ")", x + w - 8 - c.textWidth("BLUE (" + blue.size() + ")"), y + 24, 0xFF4DA3FF);
    }

    private void team(Canvas c, List<String> t, int dir, int centre, int ground, int s, int w) {
        int shown = Math.min(t.size(), 8);
        int gap = Math.min(s * 2, (w / 2 - 70) / Math.max(1, shown));
        for (int i = shown - 1; i >= 0; i--) {
            int px = centre + dir * (34 + i * gap);
            boolean lost = winAt >= 0 && side != dir;
            float heave = lost ? 0 : (float) Math.sin(time * 9f + i);
            // losers are dragged forward, everyone else leans back
            int lean = lost ? -dir * s / 2 : dir * (s / 4 + Math.round(heave * 2));
            c.rect(px - s / 2, ground, s, 2, 0x66000000);
            Scenery.body(c, t.get(i), px, ground, s, lost ? 0 : heave, lean);
            if (s >= 14 && i % 2 == 0) c.text(c.fit(t.get(i), gap * 2), px - c.textWidth(c.fit(t.get(i), gap * 2)) / 2, ground + 6 + (i % 4) * 5, Gfx.WHITE);
        }
    }
}
