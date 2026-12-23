package com.mrdon.donuttools.games;

import java.util.*;

public final class EliminationMatch extends Match {
    public enum Kind {
        BATTLE("Battle Royale", 0xFFB05CFF),
        POTATO("Hot Potato", 0xFFFF9B3D),
        CHAIRS("Musical Chairs", 0xFF4DDB9A),
        REDLIGHT("Red Light, Green Light", 0xFFFF5C5C),
        LAVA("Floor is Lava", 0xFFFF7A2E);

        final String title;
        final int color;

        Kind(String title, int color) {
            this.title = title;
            this.color = color;
        }
    }

    private static final String[] WEAPONS = {"sniped", "smashed", "outplayed", "trapped", "knocked out", "ambushed", "out-sprinted", "launched"};

    private final Kind kind;
    private final List<String> alive;
    private final Map<String, Float> outAt = new HashMap<>();
    private final Set<String> marked = new HashSet<>();
    private final List<String> holders = new ArrayList<>();
    private int round = 1;
    private float timer, fuse, passT, phaseT, endT, lavaT;
    private int phase;
    private String banner = "";

    public EliminationMatch(Kind kind, List<String> p, Random r) {
        super(p, r);
        this.kind = kind;
        alive = new ArrayList<>(players);
        phaseT = 1.0f + rnd.nextFloat();
        say(kind.title + " begins with " + players.size() + " players!");
    }

    private void out(String s) {
        alive.remove(s);
        outAt.put(s, time);
    }

    @Override
    protected void step(float dt) {
        if (alive.size() <= 1) {
            endT += dt;
            if (endT > 1.2f) finish(alive.get(0));
            return;
        }
        switch (kind) {
            case BATTLE -> stepBattle(dt);
            case POTATO -> stepPotato(dt);
            case CHAIRS -> stepChairs(dt);
            case REDLIGHT -> stepRed(dt);
            case LAVA -> stepLava(dt);
        }
    }

    private void stepBattle(float dt) {
        banner = "Round " + round;
        timer += dt;
        while (timer >= 1.1f && alive.size() > 1) {
            timer -= 1.1f;
            int k = Math.max(1, alive.size() / 7);
            for (int j = 0; j < k && alive.size() > 1; j++) {
                String v = alive.get(rnd.nextInt(alive.size()));
                String killer;
                do {
                    killer = alive.get(rnd.nextInt(alive.size()));
                } while (killer.equals(v));
                out(v);
                say(killer + " " + WEAPONS[rnd.nextInt(WEAPONS.length)] + " " + v);
            }
            round++;
        }
    }

    private void stepPotato(float dt) {
        if (holders.isEmpty()) {
            int potatoes = Math.max(1, Math.min(alive.size() - 1, alive.size() / 4));
            List<String> pool = new ArrayList<>(alive);
            Collections.shuffle(pool, rnd);
            holders.addAll(pool.subList(0, potatoes));
            fuse = 2.0f + rnd.nextFloat() * 1.6f;
            passT = 0.4f;
            say("Round " + round + ": " + potatoes + (potatoes == 1 ? " potato is" : " potatoes are") + " ticking!");
        }
        fuse -= dt;
        passT -= dt;
        if (passT <= 0) {
            passT += 0.42f;
            List<String> free = new ArrayList<>(alive);
            free.removeAll(holders);
            Collections.shuffle(free, rnd);
            for (int i = 0; i < holders.size() && i < free.size(); i++) holders.set(i, free.get(i));
        }
        marked.clear();
        marked.addAll(holders);
        banner = "Potato fuse: " + Math.max(0, Math.round(fuse * 10) / 10.0) + "s";
        if (fuse <= 0) {
            for (String h : holders) {
                out(h);
                say(h + " was blown up by the potato!");
            }
            holders.clear();
            marked.clear();
            round++;
        }
    }

    private void stepChairs(float dt) {
        phaseT -= dt;
        if (phase == 0) {
            banner = "Music playing... keep walking!";
            if (phaseT <= 0) {
                int k = Math.min(Math.max(1, alive.size() / 4), alive.size() - 1);
                List<String> pool = new ArrayList<>(alive);
                Collections.shuffle(pool, rnd);
                List<String> losers = new ArrayList<>(pool.subList(0, k));
                marked.clear();
                marked.addAll(alive);
                marked.removeAll(losers);
                for (String l : losers) {
                    out(l);
                    say(l + " had no chair!");
                }
                banner = "Music stopped! Grab a chair!";
                phase = 1;
                phaseT = 1.0f;
            }
        } else if (phaseT <= 0) {
            phase = 0;
            phaseT = 1.2f + rnd.nextFloat() * 0.8f;
            marked.clear();
            round++;
        }
    }

    private void stepRed(float dt) {
        phaseT -= dt;
        if (phase == 0) {
            banner = "GREEN LIGHT - run!";
            if (phaseT <= 0) {
                List<String> movers = new ArrayList<>();
                for (String s : alive) if (rnd.nextFloat() < 0.30f) movers.add(s);
                if (movers.isEmpty()) movers.add(alive.get(rnd.nextInt(alive.size())));
                Collections.shuffle(movers, rnd);
                while (movers.size() >= alive.size()) movers.remove(movers.size() - 1);
                for (String m : movers) {
                    out(m);
                    say(m + " moved on red!");
                }
                phase = 1;
                phaseT = 1.3f;
            }
        } else {
            banner = "RED LIGHT - freeze!";
            if (phaseT <= 0) {
                phase = 0;
                phaseT = 1.3f + rnd.nextFloat() * 0.7f;
                round++;
            }
        }
    }

    private void stepLava(float dt) {
        lavaT += dt / 2.0f;
        banner = "The lava is rising!";
        if (lavaT >= 1f) {
            lavaT = 0;
            List<String> fallen = new ArrayList<>();
            for (String s : alive) if (rnd.nextFloat() > 0.80f) fallen.add(s);
            if (fallen.isEmpty()) fallen.add(alive.get(rnd.nextInt(alive.size())));
            Collections.shuffle(fallen, rnd);
            while (fallen.size() >= alive.size()) fallen.remove(fallen.size() - 1);
            for (String f : fallen) out(f);
            say(String.join(", ", fallen.size() > 3 ? fallen.subList(0, 3) : fallen)
                    + (fallen.size() > 3 ? " +" + (fallen.size() - 3) : "") + " melted!");
            round++;
        }
    }

    @Override
    public String status() {
        if (alive.size() <= 1) return alive.get(0) + " survives!";
        return "Round " + round + "  |  " + alive.size() + " alive";
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text(kind.title, x + 8, y + 6, kind.color);
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);

        int logLines = h >= 170 ? 4 : 2;
        int logH = logLines * (c.lineHeight() + 1) + 4;
        int gx = x + 8, gy = y + 32, gw = w - 16, gh = h - 32 - logH - 4;
        c.textCentered(banner, x + w / 2, y + 19, switch (kind) {
            case REDLIGHT -> phase == 0 ? Gfx.GREEN : Gfx.RED;
            case POTATO -> 0xFFFFB347;
            default -> Gfx.WHITE;
        });

        int n = players.size();
        int cols = Math.max(1, Math.min(n, (gw + 4) / 76));
        int rows = (n + cols - 1) / cols;
        int chipH = Math.max(11, Math.min(18, (gh + 4) / rows - 4));
        int chipW = (gw - (cols - 1) * 4) / cols;

        c.scissor(gx, gy, gx + gw, gy + gh);
        for (int i = 0; i < n; i++) {
            String name = players.get(i);
            int cx = gx + (i % cols) * (chipW + 4), cy = gy + (i / cols) * (chipH + 4);
            int col = Gfx.playerColor(name);
            Float oa = outAt.get(name);
            if (oa != null) {
                float age = time - oa;
                int dy = Math.round(Gfx.outCubic(age / 0.5f) * 5);
                Gfx.chip(c, cx, cy + dy, chipW, chipH, name, col, 0.28f);
                c.rect(cx + 3, cy + dy + chipH / 2, chipW - 6, 1, Gfx.alpha(Gfx.RED, 0.8f));
                if (age < 0.6f) c.round(cx, cy + dy, chipW, chipH, 4, Gfx.alpha(Gfx.RED, 0.55f * (1 - age / 0.6f)));
            } else {
                Gfx.chip(c, cx, cy, chipW, chipH, name, col, 1f);
                if (marked.contains(name)) {
                    float pulse = 0.6f + 0.4f * (float) Math.sin(time * 9);
                    c.outline(cx - 1, cy - 1, chipW + 2, chipH + 2,
                            Gfx.alpha(kind == Kind.POTATO ? 0xFFFF9B3D : Gfx.GREEN, pulse));
                }
            }
        }
        if (kind == Kind.LAVA && alive.size() > 1) {
            int lh = Math.round(gh * 0.38f * lavaT);
            c.gradient(gx, gy + gh - lh, gx + gw, gy + gh, Gfx.alpha(0xFFFFC04D, 0.05f), Gfx.alpha(0xFFFF4A1C, 0.6f));
        }
        if (kind == Kind.REDLIGHT) {
            c.rect(gx, gy - 4, gw, 2, Gfx.alpha(phase == 0 ? Gfx.GREEN : Gfx.RED, 0.9f));
        }
        c.unscissor();

        drawLog(c, x + 8, y + h - logH, w - 16, logLines);
    }
}
