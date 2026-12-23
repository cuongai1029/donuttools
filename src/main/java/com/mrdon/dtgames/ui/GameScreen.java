package com.mrdon.dtgames.ui;

import com.mrdon.dtgames.games.Games;
import com.mrdon.dtgames.games.Gfx;
import com.mrdon.dtgames.games.Match;
import com.mrdon.dtgames.games.Sprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class GameScreen extends UiScreen {
    private final Games.Info info;
    private final List<String> players;
    private final String prize;
    private final boolean announce;
    private final List<float[]> confetti = new ArrayList<>();
    private final Random fx = new Random();

    private Match match;
    private float speed = 1f, fadeT, copiedT;
    private boolean announced, historyAdded, confettiSpawned;

    public GameScreen(Games.Info info, List<String> players, String prize, boolean announce) {
        super(Component.literal(info.name()));
        this.info = info;
        this.players = players;
        this.prize = prize;
        this.announce = announce;
        newMatch();
    }

    private void newMatch() {
        match = info.factory().create(players, new Random());
        announced = historyAdded = confettiSpawned = false;
        confetti.clear();
        speed = 1f;
    }

    private void back() {
        Minecraft.getInstance().setScreen(new DtScreen());
    }

    @Override
    public void onClose() {
        back();
    }

    @Override
    protected void draw(GuiCanvas c, int mouseX, int mouseY) {
        fadeT = Math.min(1f, fadeT + dt / 0.45f);
        float a = Gfx.outCubic(fadeT);
        copiedT = Math.max(0f, copiedT - dt);
        drawBackdrop(a);
        c.alphaMul = a;

        match.update(dt * speed);
        boolean done = match.isDone();
        if (done) onFinished();

        int m = 12;
        // top bar
        c.round(m, 10, width - 2 * m, 26, 8, Theme.BG);
        c.round(m + 6, 16, 3, 14, 2, info.color());
        c.text(info.name(), m + 16, 19, Theme.TEXT);
        String right = players.size() + " players   |   Prize: " + prize;
        c.text(c.fit(right, width / 2), width - m - 10 - Math.min(c.textWidth(right), width / 2), 19, Gfx.GOLD);

        int my0 = 44, mh = height - 44 - 46, mw = width - 2 * m;
        match.render(c, m, my0, mw, mh);

        if (done) drawWinner(c, m, my0, mw, mh);
        drawConfetti(c);
        drawControls(c, done);
        c.alphaMul = 1f;
    }

    private void onFinished() {
        if (!historyAdded) {
            historyAdded = true;
            Session.addHistory(info.name() + " - " + match.winner() + "  (" + prize + ")");
        }
        if (!confettiSpawned) {
            confettiSpawned = true;
            for (int i = 0; i < 140; i++) {
                confetti.add(new float[]{
                        fx.nextFloat() * width, -fx.nextFloat() * 90f,
                        (fx.nextFloat() - 0.5f) * 50f, 70f + fx.nextFloat() * 90f,
                        fx.nextFloat(), 2 + fx.nextInt(3), fx.nextFloat() * 6.28f});
            }
        }
        if (announce && !announced) {
            announced = true;
            LocalPlayer p = Minecraft.getInstance().player;
            if (p != null) {
                String note = match.winnerNote();
                String msg = "[DonutTools] " + info.name() + " winner: " + match.winner()
                        + (note != null ? " (" + note + ")" : "") + " | Prize: " + prize;
                if (msg.length() > 250) msg = msg.substring(0, 250);
                p.connection.sendChat(msg);
            }
        }
    }

    private void drawWinner(GuiCanvas c, int x, int y, int w, int h) {
        float t = match.doneFor();
        float dim = Gfx.clamp01(t / 0.5f);
        c.round(x, y, w, h, 6, Gfx.alpha(0xFF000000, 0.55f * dim));
        float pop = Gfx.outBack(t / 0.6f);
        int bw = Math.min(w - 30, 340), bh = 80;
        int bx = x + (w - bw) / 2, by = y + (h - bh) / 2;
        c.pose().pushMatrix();
        float sc = 0.75f + 0.25f * pop;
        c.pose().translate(bx + bw / 2f, by + bh / 2f);
        c.pose().scale(sc, sc);
        c.pose().translate(-(bx + bw / 2f), -(by + bh / 2f));
        c.round(bx - 2, by - 2, bw + 4, bh + 4, 12, Gfx.alpha(Gfx.GOLD, 0.9f * dim));
        c.round(bx, by, bw, bh, 10, 0xFF1A1508);
        c.gradient(bx + 5, by + 2, bx + bw - 5, by + bh / 2, Gfx.alpha(Gfx.GOLD, 0.20f), 0x00000000);
        int cx = bx + bw / 2;
        c.textCentered("WINNER", cx, by + 9, Gfx.GOLD);
        c.textScaled(c.fit(match.winner(), (int) ((bw - 100) / 1.7f)), cx, by + 33, 1.7f, 0xFFFFFFFF);
        String note = match.winnerNote();
        if (note != null) c.textCentered(note, cx, by + 49, Theme.MUTED);
        c.textCentered(c.fit("Prize: " + prize, bw - 20), cx, by + (note != null ? 62 : 54), Gfx.GREEN);
        // the winner's character hops beside the box
        int hop = Math.round(Math.abs((float) Math.sin(t * 6f)) * 4f);
        Sprites.face(c, match.winner(), bx + 12, by + 24 - hop, 32);
        Sprites.icon(c, info.id(), bx + bw - 40, by + 28, 3);
        c.pose().popMatrix();
    }

    private void drawConfetti(GuiCanvas c) {
        for (float[] p : confetti) {
            p[1] += p[3] * dt;
            p[0] += (p[2] + (float) Math.sin(time * 3f + p[6]) * 22f) * dt;
            if (p[1] > height + 6) {
                p[1] = -6;
                p[0] = fx.nextFloat() * width;
            }
            if (p[1] < 0) continue;
            int col = Gfx.hsv(p[4], 0.65f, 1f);
            int s = (int) p[5];
            boolean flip = Math.sin(time * 6f + p[6]) > 0;
            c.rect(Math.round(p[0]), Math.round(p[1]), flip ? s : s + 2, flip ? s + 2 : s, col);
        }
    }

    private void drawControls(GuiCanvas c, boolean done) {
        int y = height - 36, x = 12;
        if (!done) {
            String[] labels = {"1x", "2x", "4x"};
            float[] vals = {1f, 2f, 4f};
            for (int i = 0; i < 3; i++) {
                final float v = vals[i];
                chip("sp" + i, labels[i], x, y + 4, 30, 18, speed == v, () -> speed = v);
                x += 34;
            }
            button("skip", "Skip", x + 4, y + 2, 56, 22, false, true, () -> {
                int guard = 0;
                while (!match.isDone() && guard++ < 20000) match.update(0.05f);
            });
        } else if (match.doneFor() > 0.4f) {
            button("again", "Play again", x, y + 2, 92, 22, true, true, this::newMatch);
            x += 98;
            button("copy", copiedT > 0 ? "Copied!" : "Copy winner", x, y + 2, 92, 22, false, true, () -> {
                Minecraft.getInstance().keyboardHandler.setClipboard(match.winner());
                copiedT = 1.4f;
            });
        }
        button("menu", "Menu", width - 12 - 70, y + 2, 70, 22, false, true, this::back);
        c.text(c.fit(match.status(), width / 2 - 20), width / 2 - c.textWidth(c.fit(match.status(), width / 2 - 20)) / 2,
                y + 9, Theme.MUTED);
    }
}
