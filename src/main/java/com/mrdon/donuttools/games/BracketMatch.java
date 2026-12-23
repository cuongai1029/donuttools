package com.mrdon.donuttools.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class BracketMatch extends Match {
    public enum Kind {
        DICE("Dice Duel", 0xFFFFB347),
        COIN("Coin Flip", 0xFFFFD35A),
        RPS("Rock Paper Scissors", 0xFF7DD3FC),
        ARM("Arm Wrestling", 0xFFFF7B7B),
        SUMO("Sumo Ring", 0xFFC4A5FF);

        final String title;
        final int color;

        Kind(String t, int c) {
            title = t;
            color = c;
        }
    }

    private static final String[] RPS = {"ROCK", "PAPER", "SCISSORS"};

    private final Kind kind;
    private List<String> round;
    private List<String> next = new ArrayList<>();
    private int idx, roundNo = 1;
    private String a, b, champ;
    private boolean aWins;
    private int va, vb;
    private float phase, dur, gapT, endT;

    public BracketMatch(Kind kind, List<String> p, Random r) {
        super(p, r);
        this.kind = kind;
        round = new ArrayList<>(players);
        Collections.shuffle(round, rnd);
        dur = Math.max(0.6f, Math.min(3.4f, 30f / Math.max(1, players.size() - 1)));
        say("Round 1 - " + round.size() + " players");
    }

    private boolean startNextDuel() {
        while (true) {
            if (idx >= round.size()) {
                if (next.size() <= 1) return false;
                round = next;
                next = new ArrayList<>();
                idx = 0;
                roundNo++;
                say("Round " + roundNo + " - " + round.size() + " left");
                continue;
            }
            if (idx == round.size() - 1) {
                String s = round.get(idx++);
                next.add(s);
                say(s + " gets a bye");
                continue;
            }
            a = round.get(idx);
            b = round.get(idx + 1);
            idx += 2;
            aWins = rnd.nextBoolean();
            int wv = 2 + rnd.nextInt(5), lv = 1 + rnd.nextInt(wv - 1);
            va = aWins ? wv : lv;
            vb = aWins ? lv : wv;
            phase = 0;
            return true;
        }
    }

    @Override
    protected void step(float dt) {
        if (champ != null) {
            endT += dt;
            if (endT > 1.3f) finish(champ);
            return;
        }
        if (a == null) {
            gapT -= dt;
            if (gapT > 0) return;
            if (!startNextDuel()) {
                champ = next.get(0);
                say(champ + " is the champion!");
            }
            return;
        }
        phase += dt;
        if (phase >= dur) {
            String w = aWins ? a : b, l = aWins ? b : a;
            next.add(w);
            say(w + " beats " + l);
            a = null;
            b = null;
            gapT = players.size() > 12 ? 0.12f : 0.3f;
        }
    }

    @Override
    public String status() {
        if (champ != null) return champ + " wins!";
        return "Round " + roundNo + "  |  " + (round.size() - idx + next.size() + (a != null ? 2 : 0)) + " in play";
    }

    private void die(Canvas c, int x, int y, int s, int v) {
        c.round(x, y, s, s, 6, 0xFFF4F4F4);
        int[][] g = switch (v) {
            case 1 -> new int[][]{{1, 1}};
            case 2 -> new int[][]{{0, 0}, {2, 2}};
            case 3 -> new int[][]{{0, 0}, {1, 1}, {2, 2}};
            case 4 -> new int[][]{{0, 0}, {2, 0}, {0, 2}, {2, 2}};
            case 5 -> new int[][]{{0, 0}, {2, 0}, {1, 1}, {0, 2}, {2, 2}};
            default -> new int[][]{{0, 0}, {2, 0}, {0, 1}, {2, 1}, {0, 2}, {2, 2}};
        };
        for (int[] p : g) c.circle(x + s * (1 + 2 * p[0]) / 6, y + s * (1 + 2 * p[1]) / 6, Math.max(2, s / 10), 0xFF1A1A1A);
    }

    private void arena(Canvas c, int x, int y, int w, int h) {
        c.round(x, y, w, h, 6, 0xFF1B212B);
        float p = Gfx.clamp01(phase / dur);
        int ca = Gfx.playerColor(a), cb = Gfx.playerColor(b);
        int lx = x + w / 5, rx = x + w * 4 / 5, cx = x + w / 2, cy = y + h / 2;
        Gfx.chip(c, lx - Math.min(48, w / 5), y + 6, Math.min(96, w * 2 / 5), 14, a, ca, 1f);
        Gfx.chip(c, rx - Math.min(48, w / 5), y + 6, Math.min(96, w * 2 / 5), 14, b, cb, 1f);
        c.textCentered("VS", cx, y + 9, Gfx.MUTED);
        boolean resultPhase = p > 0.82f;

        switch (kind) {
            case DICE -> {
                int s = Math.min(46, h - 44);
                boolean rolling = p < 0.78f;
                int fa = rolling ? 1 + Math.floorMod((int) (phase * 18) * 7 + a.length(), 6) : va;
                int fb = rolling ? 1 + Math.floorMod((int) (phase * 18) * 5 + b.length() + 3, 6) : vb;
                int bob = rolling ? Math.round((float) Math.abs(Math.sin(phase * 14)) * 6) : 0;
                die(c, lx - s / 2, cy - s / 2 + 6 - bob, s, fa);
                die(c, rx - s / 2, cy - s / 2 + 6 - bob, s, fb);
            }
            case COIN -> {
                float t = Math.min(1f, p / 0.8f);
                double ang = t * Math.PI * 9;
                float flip = Math.abs((float) Math.cos(ang));
                boolean face = t >= 1f ? aWins : Math.cos(ang) > 0;
                int r = Math.max(14, Math.min(24, h / 4));
                int lift = Math.round((float) Math.sin(t * Math.PI) * (r * 1.4f));
                int ccy = cy + 8 - lift;
                for (int dy = -r; dy <= r; dy++) {
                    int dx = Math.max(1, Math.round((float) Math.sqrt(Math.max(0, r * r - dy * dy)) * Math.max(0.12f, flip)));
                    c.fill(cx - dx, ccy + dy, cx + dx + 1, ccy + dy + 1, dy < -r / 3 ? 0xFFFFE27A : 0xFFE0B040);
                }
                if (flip > 0.35f) c.textScaled(String.valueOf(Character.toUpperCase((face ? a : b).charAt(0))), cx, ccy, 1.5f, 0xFF7A5A10);
            }
            case RPS -> {
                int winC = Math.floorMod(a.hashCode() + b.hashCode() + roundNo, 3);
                int loseC = (winC + 2) % 3;
                int sa = aWins ? winC : loseC, sb = aWins ? loseC : winC;
                boolean shuffling = p < 0.7f;
                int ia = shuffling ? Math.floorMod((int) (phase * 9) + 1, 3) : sa;
                int ib = shuffling ? Math.floorMod((int) (phase * 9) + 2, 3) : sb;
                float sc = shuffling ? 1.2f : 1.5f;
                c.textScaled(RPS[ia], lx, cy + 6, sc, shuffling ? Gfx.WHITE : (aWins ? Gfx.GREEN : Gfx.RED));
                c.textScaled(RPS[ib], rx, cy + 6, sc, shuffling ? Gfx.WHITE : (aWins ? Gfx.RED : Gfx.GREEN));
            }
            case ARM -> {
                int bw = w * 3 / 5, bx = cx - bw / 2, by = cy + 6;
                c.round(bx, by - 5, bw, 10, 4, 0xFF2A303C);
                c.rect(bx, by - 5, bw / 5, 10, Gfx.alpha(ca, 0.45f));
                c.rect(bx + bw - bw / 5, by - 5, bw / 5, 10, Gfx.alpha(cb, 0.45f));
                float dir = aWins ? 1f : -1f;
                float m = (float) Math.sin(phase * 9) * 0.22f * (1 - p) + dir * Gfx.inOutCubic(p) * 0.92f;
                int mx = cx + Math.round(m * bw / 2f);
                c.round(mx - 8, by - 13, 16, 26, 4, Gfx.GOLD);
                c.rect(bx, by - 1, mx - bx, 2, Gfx.alpha(ca, 0.9f));
                c.rect(mx, by - 1, bx + bw - mx, 2, Gfx.alpha(cb, 0.9f));
            }
            case SUMO -> {
                int rw = Math.min(w * 3 / 5, 190), ry = cy + 12;
                c.round(cx - rw / 2, ry, rw, 8, 3, 0xFF6B4F2A);
                c.outline(cx - rw / 2, ry, rw, 8, 0xFFC9A66B);
                float dir = aWins ? 1f : -1f;
                float shake = (float) Math.sin(phase * 40) * (1 - p) * 2;
                int push = Math.round(Gfx.inOutCubic(p) * dir * (rw / 2f + 22));
                int ax = cx - 22 + push + Math.round(shake), bx = cx + 2 + push - Math.round(shake);
                float lossFade = Gfx.clamp01(1 - Math.max(0, Math.abs(push) - rw / 2f + 6) / 24f);
                c.round(ax, ry - 22, 20, 22, 4, Gfx.alpha(ca, aWins ? 1f : lossFade));
                c.round(bx, ry - 22, 20, 22, 4, Gfx.alpha(cb, aWins ? lossFade : 1f));
            }
        }
        if (resultPhase) {
            float s = Gfx.outBack((p - 0.82f) / 0.14f);
            String t = (aWins ? a : b) + " wins!";
            c.textScaled(c.fit(t, w - 20), cx, y + h - 12, 0.9f + 0.25f * s, Gfx.GOLD);
        }
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text(kind.title, x + 8, y + 6, kind.color);
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);
        int logLines = h >= 170 ? 4 : 2;
        int logH = logLines * (c.lineHeight() + 1) + 4;
        int ah = h - 22 - logH - 6;
        if (a != null && b != null && ah > 50) {
            arena(c, x + 8, y + 20, w - 16, ah);
        } else if (champ != null) {
            c.textScaled(champ, x + w / 2f, y + 20 + ah / 2f, 1.7f, Gfx.GOLD);
            c.textCentered("Champion", x + w / 2, y + 20 + ah / 2 + 16, Gfx.MUTED);
        } else {
            c.textCentered("Next match...", x + w / 2, y + 20 + ah / 2, Gfx.MUTED);
        }
        drawLog(c, x + 8, y + h - logH, w - 16, logLines);
    }
}
