package com.mrdon.donuttools;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SafetyConfirmScreen extends Screen {
    private final SafetyGuard.Pending pending;
    private final Screen parent;
    private final long openedAt = System.currentTimeMillis();
    private Button confirmButton;
    private boolean done;

    public SafetyConfirmScreen(SafetyGuard.Pending pending, Screen parent) {
        super(Component.literal("Spending warning"));
        this.pending = pending;
        this.parent = parent;
    }

    private int secondsLeft() {
        long left = SafetyConfig.delay * 1000L - (System.currentTimeMillis() - openedAt);
        return left <= 0 ? 0 : (int) Math.ceil(left / 1000.0);
    }

    private Component confirmLabel() {
        int s = secondsLeft();
        return Component.literal(s > 0 ? "Confirm (" + s + "s)" : "Confirm");
    }

    @Override
    protected void init() {
        int w = 100, h = 20, gap = 10;
        int cx = this.width / 2;
        int y = this.height / 2 + 32;
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> finish(false))
                .bounds(cx - w - gap / 2, y, w, h).build());
        confirmButton = addRenderableWidget(Button.builder(confirmLabel(), b -> finish(true))
                .bounds(cx + gap / 2, y, w, h).build());
        confirmButton.active = secondsLeft() == 0;
    }

    @Override
    public void tick() {
        if (confirmButton != null) {
            confirmButton.active = secondsLeft() == 0;
            confirmButton.setMessage(confirmLabel());
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 58;
        int bottom = this.height / 2 + 62;
        g.fill(cx - 140, top - 2, cx + 140, bottom + 2, 0xFFB03030);
        g.fill(cx - 138, top, cx + 138, bottom, 0xF0101418);

        g.drawCenteredString(this.font, "SPENDING WARNING", cx, top + 10, 0xFFFF5555);
        g.drawCenteredString(this.font,
                pending.pay() ? "This /pay is over your limit." : "This purchase is over your limit.",
                cx, top + 28, 0xFFFFFFFF);
        g.drawCenteredString(this.font, fit(pending.what(), 250), cx, top + 42, 0xFFDDDDDD);
        g.drawCenteredString(this.font,
                "Amount: " + Money.format(pending.amount()) + "   |   Limit: " + Money.format(pending.limit()),
                cx, top + 58, 0xFFFFD866);
    }

    private String fit(String s, int maxWidth) {
        if (this.font.width(s) <= maxWidth) return s;
        String t = s;
        while (t.length() > 1 && this.font.width(t + "...") > maxWidth) t = t.substring(0, t.length() - 1);
        return t + "...";
    }

    @Override
    public void onClose() {
        finish(false);
    }

    private void finish(boolean ok) {
        if (done) return;
        done = true;
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(parent);
        if (ok) mc.schedule(() -> SafetyGuard.confirm(pending));
    }
}
