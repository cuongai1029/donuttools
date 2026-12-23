package com.mrdon.donuttools.games;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class Match {
    protected final List<String> players;
    protected final Random rnd;
    protected float time;
    protected boolean done;
    protected String winner;
    protected float doneFor;
    private final ArrayList<String> log = new ArrayList<>();

    protected Match(List<String> players, Random rnd) {
        this.players = new ArrayList<>(players);
        this.rnd = rnd;
    }

    /** Advances the simulation; large steps are split so results do not depend on frame rate. */
    public final void update(float dt) {
        if (dt <= 0) return;
        if (done) {
            doneFor += dt;
            return;
        }
        float left = dt;
        while (left > 0 && !done) {
            float s = Math.min(left, 1f / 30f);
            time += s;
            step(s);
            left -= s;
        }
    }

    protected abstract void step(float dt);

    public abstract void render(Canvas c, int x, int y, int w, int h);

    public abstract String status();

    public boolean isDone() { return done; }
    public String winner() { return winner; }
    /** Optional extra line shown under the winner (e.g. the winning team). */
    public String winnerNote() { return null; }
    public float time() { return time; }
    public float doneFor() { return doneFor; }

    protected void finish(String w) {
        done = true;
        winner = w;
    }

    protected void say(String s) {
        log.add(s);
        if (log.size() > 60) log.remove(0);
    }

    public List<String> recent(int n) {
        return log.subList(Math.max(0, log.size() - n), log.size());
    }

    protected void drawLog(Canvas c, int x, int y, int w, int lines) {
        List<String> r = recent(lines);
        for (int i = 0; i < r.size(); i++) {
            float fade = 0.45f + 0.55f * (i + 1) / Math.max(1, r.size());
            c.text(c.fit(r.get(i), w), x, y + i * (c.lineHeight() + 1), Gfx.alpha(0xFFDDE3EE, fade));
        }
    }
}
