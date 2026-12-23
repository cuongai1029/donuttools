package com.mrdon.donuttools.ui;

import com.mrdon.donuttools.Money;
import com.mrdon.donuttools.SafetyConfig;
import com.mrdon.donuttools.games.Games;
import com.mrdon.donuttools.games.Gfx;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class DtScreen extends UiScreen {
    private static final String[] TABS = {"Safety", "Tools", "Style"};
    private static final String[] DEMO = {"Steve", "Alex", "Notch", "Herobrine", "Dream", "Technoblade", "Ninja", "Sapnap",
            "George", "Karl", "Quackity", "Tubbo", "Ranboo", "Wilbur", "Philza", "Fundy", "Skeppy", "BadBoyHalo"};
    private static final int SW = 104;

    private EditBox boxBuy, boxPay, boxAdd, boxPrize;
    private boolean syncing, ready;
    private float openT, contentT = 1f, scrollT, scrollV, maxScroll;
    private int lastTab = -1, lastPage = -1;
    private int px, py, pw, ph, cx, cy, cw, ch;
    private String hoverBlurb;

    public DtScreen() {
        super(Component.literal("DonutTools"));
    }

    // ---------------------------------------------------------------- setup

    @Override
    protected void init() {
        boxBuy = makeBox(86, "75m, 1.5b", v -> limitEdited(v, true));
        boxPay = makeBox(86, "75m, 1.5b", v -> limitEdited(v, false));
        boxAdd = makeBox(112, "Player name", null);
        boxAdd.setFilter(s -> s.matches("[A-Za-z0-9_.]*"));
        boxAdd.setMaxLength(24);
        boxPrize = makeBox(150, "e.g. Netherite Sword", v -> Session.prize = v);
        boxPrize.setMaxLength(48);
        boxPrize.setValue(Session.prize);
    }

    private EditBox makeBox(int w, String hint, Consumer<String> responder) {
        EditBox b = new EditBox(this.font, 0, 0, w, 10, Component.empty());
        b.setBordered(false);
        b.setMaxLength(16);
        b.setHint(Component.literal(hint).withStyle(ChatFormatting.DARK_GRAY));
        if (responder != null) b.setResponder(responder);
        b.visible = false;
        addRenderableWidget(b);
        return b;
    }

    private void limitEdited(String v, boolean buy) {
        if (syncing) return;
        double d = Money.parse(v);
        if (Double.isNaN(d)) return;
        if (buy) SafetyConfig.buyLimit = d;
        else SafetyConfig.payLimit = d;
        SafetyConfig.save();
    }

    private void setLimit(boolean buy, double v) {
        if (buy) SafetyConfig.buyLimit = v;
        else SafetyConfig.payLimit = v;
        SafetyConfig.save();
    }

    private void syncBox(EditBox b, double value) {
        if (b.isFocused()) return;
        String t = Money.format(value);
        if (!t.equals(b.getValue())) {
            syncing = true;
            b.setValue(t);
            syncing = false;
        }
    }

    private void place(EditBox b, int x, int y) {
        b.setX(x);
        b.setY(y);
        b.visible = ready && y >= cy1 && y + 10 <= cy2;
    }

    // ---------------------------------------------------------------- frame

    @Override
    protected void draw(GuiCanvas c, int mouseX, int mouseY) {
        openT = Math.min(1f, openT + dt / 0.55f);
        float open = Gfx.outQuint(openT);
        if (Session.tab != lastTab || Session.page != lastPage) {
            lastTab = Session.tab;
            lastPage = Session.page;
            contentT = 0;
            scrollT = scrollV = 0;
            hoverBlurb = null;
        }
        contentT = Math.min(1f, contentT + dt / 0.40f);
        scrollV += (scrollT - scrollV) * (1f - (float) Math.exp(-14f * dt));
        ready = openT >= 1f && contentT >= 0.85f;
        boxBuy.visible = boxPay.visible = boxAdd.visible = boxPrize.visible = false;

        pw = Math.min(width - 20, 570);
        ph = Math.min(height - 20, 336);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cx = px + SW + 22;
        cy = py + 42;
        cw = pw - SW - 36;
        ch = ph - 42 - 12;

        drawBackdrop(open);
        c.alphaMul = open;
        float sc = 0.92f + 0.08f * open;
        c.pose().pushPose();
        c.pose().translate(width / 2f, height / 2f + (1 - open) * 10f, 0f);
        c.pose().scale(sc, sc, 1f);
        c.pose().translate(-width / 2f, -height / 2f, 0f);

        drawFrame(c);

        float ca = Gfx.outCubic(contentT) * open;
        c.alphaMul = ca;
        c.pose().pushPose();
        c.pose().translate(0f, Math.round((1 - Gfx.outQuint(contentT)) * 14f), 0f);
        switch (Session.tab) {
            case 0 -> pageSafety(c);
            case 1 -> {
                if (Session.page == Session.PAGE_PICK) pagePick(c);
                else if (Session.page == Session.PAGE_SETUP) pageSetup(c);
                else pageTools(c);
            }
            default -> pageStyle(c);
        }
        c.pose().popPose();
        c.pose().popPose();
        c.alphaMul = 1f;
    }

    private String pageTitle() {
        if (Session.tab == 0) return "Spending Safety";
        if (Session.tab == 2) return "Style";
        return switch (Session.page) {
            case Session.PAGE_PICK -> "Choose a mini game";
            case Session.PAGE_SETUP -> "Players & prize";
            default -> "Tools";
        };
    }

    private void drawFrame(GuiCanvas c) {
        for (int i = 5; i >= 1; i--) {
            c.round(px - i * 2, py - i * 2 + 5, pw + i * 4, ph + i * 4, 12 + i, Gfx.alpha(0xFF000000, 0.05f));
        }
        c.round(px, py, pw, ph, 10, Theme.BG);
        c.gradient(px + 5, py + 3, px + pw - 5, py + 44, Gfx.alpha(Theme.accent(), 0.10f), 0x00000000);
        int segs = 48;
        for (int i = 0; i < segs; i++) {
            c.fill(px + 10 + i * (pw - 20) / segs, py, px + 10 + (i + 1) * (pw - 20) / segs, py + 2,
                    Gfx.mix(Theme.accent2(), Theme.accent(), i / (float) segs));
        }

        // sidebar
        c.round(px + 8, py + 10, SW, ph - 18, 8, Theme.SIDEBAR);
        c.text("DonutTools", px + 18, py + 19, Theme.accent());
        int ty0 = py + 42, th = 26;
        float ind = anim("ind", Session.tab, 13f, Session.tab);
        int iy = ty0 + Math.round(ind * th);
        c.round(px + 12, iy, SW - 8, th - 3, 6, Gfx.alpha(Theme.accent(), 0.20f));
        c.round(px + 12, iy + 4, 3, th - 11, 2, Theme.accent());
        for (int i = 0; i < TABS.length; i++) {
            final int ti = i;
            int ry = ty0 + i * th;
            boolean hov = inside(px + 12, ry, SW - 8, th - 3);
            float hv = anim("tab" + i, hov ? 1 : 0, 16f, 0);
            float act = anim("tabact" + i, Session.tab == i ? 1 : 0, 14f, Session.tab == i ? 1 : 0);
            int col = Gfx.mix(Gfx.mix(Theme.MUTED, 0xFFFFFFFF, hv * 0.7f), Theme.accent(), act);
            c.text(TABS[i], px + 24 + Math.round(hv * 2f), ry + (th - 3 - c.lineHeight()) / 2 + 1, col);
            addHit(px + 12, ry, SW - 8, th - 3, () -> {
                Session.tab = ti;
                Session.page = Session.PAGE_HOME;
            });
        }
        boolean on = SafetyConfig.enabled;
        int pillY = py + ph - 34;
        c.round(px + 14, pillY, SW - 12, 18, 9, Gfx.alpha(on ? Gfx.GREEN : Gfx.RED, 0.15f));
        c.circle(px + 25, pillY + 9, 3, on ? Gfx.GREEN : Gfx.RED);
        c.text(on ? "Safety on" : "Safety off", px + 34, pillY + 5, on ? Gfx.GREEN : Gfx.RED);

        // header
        c.text(pageTitle(), cx, py + 16, Theme.TEXT);
        c.round(cx, py + 29, 22, 2, 1, Theme.accent());
        if (Session.tab == 1 && Session.page != Session.PAGE_HOME) {
            button("back", "< Back", px + pw - 72, py + 11, 60, 18, false, true,
                    () -> Session.page = Session.page == Session.PAGE_SETUP ? Session.PAGE_PICK : Session.PAGE_HOME);
        }
    }

    // ---------------------------------------------------------------- Safety

    private void pageSafety(GuiCanvas c) {
        clip(cx - 4, cy - 2, cx + cw + 4, cy + ch);
        int y0 = cy - Math.round(scrollV), y = y0;

        card(cx, y, cw, 36);
        c.text("Spending safety", cx + 10, y + 8, Theme.TEXT);
        c.text(c.fit("Warns before big /pay and expensive purchases.", cw - 70), cx + 10, y + 20, Theme.MUTED);
        toggle("safe", cx + cw - 40, y + 11, SafetyConfig.enabled, () -> {
            SafetyConfig.enabled = !SafetyConfig.enabled;
            SafetyConfig.save();
        });
        y += 44;

        limitCard(c, y, "Warn on purchases above", "Items priced over this show a Cancel / Confirm popup.", boxBuy, true);
        y += 66;
        limitCard(c, y, "Confirm /pay above", "Sending more than this asks you to confirm first.", boxPay, false);
        y += 66;

        card(cx, y, cw, 40);
        c.text("Confirm delay", cx + 10, y + 8, Theme.TEXT);
        c.text("How long the Confirm button stays locked.", cx + 10, y + 20, Theme.MUTED);
        int bx = cx + cw - 100;
        button("dm", "-", bx, y + 9, 22, 22, false, SafetyConfig.delay > 1, () -> {
            SafetyConfig.delay--;
            SafetyConfig.save();
        });
        c.textCentered(SafetyConfig.delay + "s", bx + 50, y + 16, Theme.TEXT);
        button("dp", "+", bx + 78, y + 9, 22, 22, false, SafetyConfig.delay < 30, () -> {
            SafetyConfig.delay++;
            SafetyConfig.save();
        });
        y += 48;
        maxScroll = Math.max(0, (y - y0) - ch + 4);
        unclip();
    }

    private void limitCard(GuiCanvas c, int y, String title, String sub, EditBox box, boolean buy) {
        double val = buy ? SafetyConfig.buyLimit : SafetyConfig.payLimit;
        syncBox(box, val);
        card(cx, y, cw, 58);
        c.text(title, cx + 10, y + 7, Theme.TEXT);
        c.text(c.fit(sub, cw - 20), cx + 10, y + 19, Theme.MUTED);
        int ix = cx + 10, iy = y + 34, iw = 92;
        String raw = box.getValue();
        boolean invalid = !raw.isEmpty() && Double.isNaN(Money.parse(raw));
        field(ix, iy, iw, 16, box.isFocused(), invalid);
        place(box, ix + 6, iy + 3);
        String[] labels = {"Off", "10M", "50M", "100M", "1B"};
        double[] vals = {0, 1e7, 5e7, 1e8, 1e9};
        int bx = ix + iw + 8;
        for (int i = 0; i < labels.length; i++) {
            final double v = vals[i];
            int w = c.textWidth(labels[i]) + 14;
            if (bx + w > cx + cw - 6) break;
            chip((buy ? "b" : "p") + i, labels[i], bx, iy, w, 16, Math.abs(val - v) < 1, () -> setLimit(buy, v));
            bx += w + 4;
        }
    }

    // ---------------------------------------------------------------- Tools

    private void pageTools(GuiCanvas c) {
        clip(cx - 4, cy - 2, cx + cw + 4, cy + ch);
        int y0 = cy - Math.round(scrollV), y = y0;

        int h = 66;
        boolean hov = inside(cx, y, cw, h);
        float hv = anim("mg", hov ? 1 : 0, 14f, 0);
        int lift = Math.round(hv * 2f);
        c.round(cx, y + 3, cw, h, 9, 0x55000000);
        c.round(cx, y - lift, cw, h, 9, Gfx.mix(Theme.accent2(), Theme.accent(), 0.25f + 0.30f * hv));
        c.gradient(cx + 5, y - lift + 1, cx + cw - 5, y - lift + h / 2, 0x33FFFFFF, 0x00FFFFFF);
        c.textScaled(String.valueOf(Games.ALL.size()), cx + 34, y - lift + h / 2f, 2.3f, 0xFFFFFFFF);
        c.text("Mini Games", cx + 68, y - lift + 15, 0xFFFFFFFF);
        c.text(c.fit("Tug of war, races, duels and luck games for your events.", cw - 84), cx + 68, y - lift + 29, 0xDDFFFFFF);
        c.text(c.fit("Pick a game, set players and a prize  >", cw - 84), cx + 68, y - lift + 43, 0xAAFFFFFF);
        addHit(cx, y, cw, h, () -> Session.page = Session.PAGE_PICK);
        y += h + 14;

        c.text("Recent results", cx, y, Theme.MUTED);
        y += 14;
        if (Session.history.isEmpty()) {
            c.text("Nothing played yet - start a mini game!", cx, y, 0xFF5E687B);
            y += 14;
        } else {
            for (String line : Session.history) {
                card(cx, y, cw, 20);
                c.text(c.fit(line, cw - 20), cx + 10, y + 6, Theme.TEXT);
                y += 24;
            }
        }
        maxScroll = Math.max(0, (y - y0) - ch + 4);
        unclip();
    }

    private void pagePick(GuiCanvas c) {
        int footerH = 42;
        int gh = ch - footerH - 4;
        clip(cx - 4, cy - 2, cx + cw + 4, cy + gh);
        int cols = cw >= 360 ? 3 : 2, gap = 8;
        int cwid = (cw - gap * (cols - 1)) / cols, cardH = 44;
        int y0 = cy - Math.round(scrollV);
        hoverBlurb = null;
        List<Games.Info> all = Games.ALL;
        for (int i = 0; i < all.size(); i++) {
            Games.Info info = all.get(i);
            int x = cx + (i % cols) * (cwid + gap), y = y0 + (i / cols) * (cardH + gap);
            if (y + cardH < cy - 4 || y > cy + gh + 4) continue;
            boolean sel = info.id().equals(Session.gameId), hov = inside(x, y, cwid, cardH);
            float hv = anim("g:" + info.id(), hov ? 1 : 0, 16f, 0);
            float sv = anim("gs:" + info.id(), sel ? 1 : 0, 14f, sel ? 1 : 0);
            int lift = Math.round(hv * 2f);
            c.round(x, y + 2, cwid, cardH, 7, 0x44000000);
            int body = Gfx.mix(Gfx.mix(Theme.CARD, Theme.CARD_HOVER, hv), Gfx.mix(Theme.CARD, Theme.accent2(), 0.55f), sv);
            c.round(x, y - lift, cwid, cardH, 7, body);
            c.round(x + 4, y - lift + 7, 3, cardH - 14, 2, info.color());
            c.text(c.fit(info.name(), cwid - 30), x + 13, y - lift + 9, Theme.TEXT);
            c.text(c.fit(info.category() + "  |  " + info.minPlayers() + "+ players", cwid - 20), x + 13, y - lift + 24,
                    Gfx.alpha(info.color(), 0.95f));
            if (sv > 0.02f) {
                c.circle(x + cwid - 11, y - lift + 11, 5, Gfx.alpha(Theme.accent(), sv));
                c.rect(x + cwid - 13, y - lift + 11, 2, 2, Gfx.alpha(0xFFFFFFFF, sv));
                c.rect(x + cwid - 11, y - lift + 9, 2, 4, Gfx.alpha(0xFFFFFFFF, sv));
            }
            if (hov) hoverBlurb = info.blurb();
            addHit(x, y, cwid, cardH, () -> Session.gameId = info.id());
        }
        int rows = (all.size() + cols - 1) / cols;
        maxScroll = Math.max(0, rows * (cardH + gap) - gap - gh + 4);
        unclip();

        int fy = cy + ch - footerH;
        card(cx, fy, cw, footerH - 2);
        Games.Info sel = Session.game();
        String head = sel != null ? sel.name() : "No game selected";
        String blurb = hoverBlurb != null ? hoverBlurb : sel != null ? sel.blurb() : "Pick a game to continue.";
        c.text(c.fit(head, cw - 110), cx + 10, fy + 8, sel != null ? Theme.accent() : Theme.MUTED);
        c.text(c.fit(blurb, cw - 110), cx + 10, fy + 22, Theme.MUTED);
        button("next", "Next", cx + cw - 82, fy + 9, 72, 22, true, sel != null, () -> Session.page = Session.PAGE_SETUP);
    }

    private void pageSetup(GuiCanvas c) {
        Games.Info g = Session.game();
        if (g == null) {
            Session.page = Session.PAGE_PICK;
            return;
        }
        int footerH = 38, gap = 10;
        int bodyH = ch - footerH - 4;
        int lw = (cw - gap) * 52 / 100, rw = cw - gap - lw, rx = cx + lw + gap;
        int n = Session.players.size();
        boolean enough = n >= g.minPlayers();

        // ---- players
        card(cx, cy, lw, bodyH);
        c.text("Players (" + n + ")", cx + 10, cy + 8, Theme.TEXT);
        if (!enough) {
            String need = "need " + g.minPlayers() + "+";
            c.text(need, cx + lw - 10 - c.textWidth(need), cy + 8, Gfx.RED);
        }
        int iy = cy + 24;
        field(cx + 10, iy, lw - 20 - 50, 16, boxAdd.isFocused(), false);
        place(boxAdd, cx + 16, iy + 3);
        button("add", "Add", cx + lw - 10 - 44, iy - 1, 44, 18, true, true, this::addFromBox);

        int ly = iy + 24, lh = bodyH - (ly - cy) - 30;
        clip(cx + 6, ly, cx + lw - 6, ly + lh);
        int rowH = 14;
        int sy = ly - Math.round(scrollV);
        for (int i = 0; i < n; i++) {
            String name = Session.players.get(i);
            int ry = sy + i * rowH;
            if (ry + rowH < ly || ry > ly + lh) continue;
            if (i % 2 == 0) c.rect(cx + 8, ry, lw - 16, rowH, 0x14FFFFFF);
            c.circle(cx + 16, ry + rowH / 2, 3, Gfx.playerColor(name));
            c.text(c.fit(name, lw - 60), cx + 24, ry + 3, Theme.TEXT);
            boolean xh = inside(cx + lw - 26, ry, 16, rowH);
            c.text("x", cx + lw - 21, ry + 3, xh ? Gfx.RED : Theme.MUTED);
            addHit(cx + lw - 26, ry, 16, rowH, () -> Session.removePlayer(name));
        }
        if (n == 0) c.text("Type a name, or let players !join in chat", cx + 12, ly + 4, 0xFF5E687B);
        maxScroll = Math.max(0, n * rowH - lh);
        unclip();

        int by = cy + bodyH - 24;
        chip("listen", Session.listening ? "!join: ON" : "!join: OFF", cx + 10, by, 62, 16, Session.listening,
                () -> Session.listening = !Session.listening);
        button("demo", "+8", cx + lw - 10 - 40 - 4 - 28, by, 28, 16, false, true, this::addDemo);
        button("clear", "Clear", cx + lw - 10 - 40, by, 40, 16, false, n > 0, Session.players::clear);

        // ---- prize
        card(rx, cy, rw, bodyH);
        c.text("Prize", rx + 10, cy + 8, Theme.TEXT);
        int half = (rw - 24) / 2;
        chip("pitem", "Item", rx + 10, cy + 22, half, 16, !Session.prizeMoney, () -> Session.prizeMoney = false);
        chip("pmoney", "Money", rx + 14 + half, cy + 22, half, 16, Session.prizeMoney, () -> Session.prizeMoney = true);
        field(rx + 10, cy + 44, rw - 20, 16, boxPrize.isFocused(), false);
        place(boxPrize, rx + 16, cy + 47);
        c.text(c.fit("Announce winner in chat", rw - 60), rx + 10, cy + 70, Theme.MUTED);
        toggle("announce", rx + rw - 40, cy + 67, Session.announce, () -> Session.announce = !Session.announce);

        int sy2 = cy + 92;
        c.rect(rx + 10, sy2 - 6, rw - 20, 1, 0x22FFFFFF);
        c.text(c.fit(g.name(), rw - 20), rx + 10, sy2, g.color());
        c.text(c.fit(g.category() + " game", rw - 20), rx + 10, sy2 + 12, Theme.MUTED);
        c.text(c.fit("Prize: " + Session.prizeDisplay(), rw - 20), rx + 10, sy2 + 26, Gfx.GOLD);

        // ---- footer
        int fy = cy + ch - footerH + 4;
        String hint = enough ? "Ready: " + n + " players" : "Add " + (g.minPlayers() - n) + " more player(s)";
        c.text(c.fit(hint, cw - 130), cx, fy + 9, enough ? Gfx.GREEN : Theme.MUTED);
        button("start", "Start game", cx + cw - 110, fy, 110, 24, true, enough, () ->
                Minecraft.getInstance().setScreen(new GameScreen(g, new ArrayList<>(Session.players),
                        Session.prizeDisplay(), Session.announce)));
    }

    private void addFromBox() {
        if (Session.addPlayer(boxAdd.getValue())) {
            boxAdd.setValue("");
            scrollT = 1e6f;
        }
    }

    private void addDemo() {
        int added = 0;
        for (String d : DEMO) {
            if (added >= 8) break;
            if (Session.addPlayer(d)) added++;
        }
        int k = 1;
        while (added < 8 && k < 500) if (Session.addPlayer("Guest" + k++)) added++;
    }

    // ---------------------------------------------------------------- Style

    private void pageStyle(GuiCanvas c) {
        clip(cx - 4, cy - 2, cx + cw + 4, cy + ch);
        int y0 = cy - Math.round(scrollV), y = y0;
        card(cx, y, cw, 78);
        c.text("Accent color", cx + 10, y + 8, Theme.TEXT);
        c.text("Changes buttons, highlights and the background glow.", cx + 10, y + 20, Theme.MUTED);
        for (int i = 0; i < Theme.NAMES.length; i++) {
            final int idx = i;
            int sx = cx + 24 + i * 72, sy = y + 46;
            boolean hov = inside(sx - 14, sy - 14, 28, 28);
            float hv = anim("sw" + i, hov ? 1 : 0, 16f, 0);
            float sel = anim("sws" + i, SafetyConfig.accent == i ? 1 : 0, 14f, SafetyConfig.accent == i ? 1 : 0);
            if (sel > 0.02f) c.circle(sx, sy, 13, Gfx.alpha(0xFFFFFFFF, 0.85f * sel));
            c.circle(sx, sy, 10 + Math.round(hv * 2f), Theme.accentOf(i));
            c.textCentered(Theme.NAMES[i], sx, sy + 17, SafetyConfig.accent == i ? Theme.TEXT : Theme.MUTED);
            addHit(sx - 14, sy - 14, 28, 28, () -> {
                SafetyConfig.accent = idx;
                SafetyConfig.save();
            });
        }
        y += 86;
        card(cx, y, cw, 36);
        c.text("Floating particles", cx + 10, y + 8, Theme.TEXT);
        c.text("Soft dots drifting behind the menu.", cx + 10, y + 20, Theme.MUTED);
        toggle("particles", cx + cw - 40, y + 11, SafetyConfig.particles, () -> {
            SafetyConfig.particles = !SafetyConfig.particles;
            SafetyConfig.save();
        });
        y += 44;
        maxScroll = Math.max(0, (y - y0) - ch + 4);
        unclip();
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        scrollT = Math.max(0f, Math.min(maxScroll, scrollT - (float) sy * 28f));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if ((key == 257 || key == 335) && boxAdd != null && boxAdd.isFocused()) {
            addFromBox();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
