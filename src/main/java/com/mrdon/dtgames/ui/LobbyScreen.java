package com.mrdon.dtgames.ui;

import com.mrdon.dtgames.games.Games;
import com.mrdon.dtgames.games.Gfx;
import com.mrdon.dtgames.games.Sprites;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;

/** Countdown before a game, with the players who have joined. */
public final class LobbyScreen extends UiScreen {
    private final Games.Info info;
    private float left = 60f;

    public LobbyScreen(Games.Info info) {
        super(Component.literal("Lobby"));
        this.info = info;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(new DtScreen());
    }

    private void start() {
        Minecraft.getInstance().setScreen(new GameScreen(info, new ArrayList<>(Session.players),
                Session.prizeDisplay(), Session.announce));
    }

    @Override
    protected void draw(GuiCanvas c, int mouseX, int mouseY) {
        drawBackdrop(1f);
        left = Math.max(0f, left - dt);
        boolean enough = Session.players.size() >= info.minPlayers();
        int m = 12, w = width - 2 * m;
        c.round(m, 8, w, 62, 8, Theme.BG);
        c.text(info.name(), m + 10, 14, Theme.TEXT);
        Sprites.icon(c, info.id(), m + 10, 30, 3);
        int secs = (int) Math.ceil(left);
        c.textScaled(String.format("%d:%02d", secs / 60, secs % 60), width / 2f, 30, 3f, secs <= 10 ? Gfx.RED : Gfx.GOLD);
        c.textCentered("Type !join <name> in chat", width / 2, 52, Theme.MUTED);
        for (int i = 1; i <= 10; i++) {
            final int minutes = i;
            chip("min" + i, i + "m", m + (i - 1) * 24, 76, 22, 16, false, () -> left = minutes * 60f);
        }
        chip("add30", "+30s", m + 246, 76, 34, 16, false, () -> left += 30f);
        chip("add60", "+1m", m + 284, 76, 34, 16, false, () -> left += 60f);

        int top = 98, boxH = height - top - 40;
        c.round(m, top, w, boxH, 8, Theme.BG);
        c.text("Players: " + Session.players.size(), m + 10, top + 8, Gfx.GREEN);
        int cols = Math.max(1, (w - 12) / 96), rows = Math.max(1, (boxH - 26) / 18);
        int shown = Math.min(Session.players.size(), cols * rows);
        for (int i = 0; i < shown; i++) {
            // newest players stay visible when the box is full
            String name = Session.players.get(Session.players.size() - shown + i);
            int px = m + 8 + (i % cols) * 96, py = top + 24 + (i / cols) * 18;
            Sprites.face(c, name, px, py, 14);
            c.text(c.fit(name, 74), px + 18, py + 3, Theme.TEXT);
        }
        button("lback", "Back", m, height - 32, 70, 22, false, true, this::onClose);
        button("lstart", enough ? "Start now" : "Need players", width - m - 100, height - 32, 100, 22, true, enough, this::start);
        if (left <= 0f && enough) start();
    }
}
