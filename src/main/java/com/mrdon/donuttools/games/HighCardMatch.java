package com.mrdon.donuttools.games;

import java.util.*;

public final class HighCardMatch extends Match {
    private record Card(int rank, int suit) {}

    private static final String[] SUIT = {"C", "D", "H", "S"};
    private static final int[] SUIT_COL = {0xFF1A1F2B, 0xFFD6344A, 0xFFD6344A, 0xFF1A1F2B};

    private final int n;
    private final Card[] card;
    private final float gap;
    private final int best;
    private final float lastReveal;
    private float endT;

    public HighCardMatch(List<String> p, Random r) {
        super(p, r);
        n = players.size();
        List<Card> deck = new ArrayList<>();
        for (int d = 0; d <= n / 52; d++)
            for (int s = 0; s < 4; s++) for (int rk = 2; rk <= 14; rk++) deck.add(new Card(rk, s));
        Collections.shuffle(deck, rnd);
        card = new Card[n];
        int b = 0;
        for (int i = 0; i < n; i++) {
            card[i] = deck.get(i);
            Card cb = card[b];
            if (card[i].rank() > cb.rank() || (card[i].rank() == cb.rank() && card[i].suit() > cb.suit())) b = i;
        }
        best = b;
        gap = Math.max(0.15f, Math.min(0.7f, 12f / n));
        lastReveal = 0.6f + (n - 1) * gap + 0.4f;
    }

    private static String rankText(int r) {
        return switch (r) {
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            case 14 -> "A";
            default -> String.valueOf(r);
        };
    }

    @Override
    protected void step(float dt) {
        if (time >= lastReveal) {
            if (endT == 0) say(players.get(best) + " draws the highest card!");
            endT += dt;
            if (endT > 1.5f) finish(players.get(best));
        }
    }

    @Override
    public String status() {
        int shown = Math.max(0, Math.min(n, (int) ((time - 0.6f) / gap) + 1));
        return time >= lastReveal ? players.get(best) + " wins!" : "Cards drawn: " + shown + "/" + n;
    }

    @Override
    public void render(Canvas c, int x, int y, int w, int h) {
        Gfx.panel(c, x, y, w, h);
        c.text("High Card", x + 8, y + 6, 0xFF4DDB9A);
        String st = c.fit(status(), w / 2);
        c.text(st, x + w - 8 - c.textWidth(st), y + 6, Gfx.MUTED);

        int cw = n <= 12 ? 40 : n <= 30 ? 30 : 22;
        int ch = n <= 12 ? 54 : n <= 30 ? 42 : 32;
        boolean names = n <= 30;
        int cellH = ch + (names ? 12 : 4);
        int cols = Math.max(1, Math.min(n, (w - 16) / (cw + 6)));
        int rows = (n + cols - 1) / cols;
        int gx = x + (w - (cols * (cw + 6) - 6)) / 2, gy = y + 24;
        c.scissor(x, y + 20, x + w, y + h - 2);
        int curBest = -1;
        for (int i = 0; i < n; i++) {
            float rv = (time - (0.6f + i * gap)) / 0.35f;
            if (rv >= 1f) {
                Card cb = curBest < 0 ? null : card[curBest];
                if (cb == null || card[i].rank() > cb.rank() || (card[i].rank() == cb.rank() && card[i].suit() > cb.suit())) curBest = i;
            }
        }
        for (int i = 0; i < n; i++) {
            int cx = gx + (i % cols) * (cw + 6), cy = gy + (i / cols) * cellH;
            if (cy > y + h) continue;
            float rv = Gfx.clamp01((time - (0.6f + i * gap)) / 0.35f);
            float scaleX = Math.abs((float) Math.cos(rv * Math.PI));
            boolean faceUp = rv >= 0.5f;
            int dw = Math.max(2, Math.round(cw * scaleX));
            int dx = cx + (cw - dw) / 2;
            if (!faceUp) {
                c.round(dx, cy, dw, ch, 4, 0xFF3B5BDB);
                if (dw > 8) c.outline(dx + 3, cy + 3, dw - 6, ch - 6, 0x66FFFFFF);
            } else {
                c.round(dx, cy, dw, ch, 4, 0xFFF4F4F4);
                if (dw > cw * 0.6f) {
                    int col = SUIT_COL[card[i].suit()];
                    c.textScaled(rankText(card[i].rank()), cx + cw / 2f, cy + ch / 2f - 3, ch > 40 ? 1.3f : 1.0f, col);
                    c.textCentered(SUIT[card[i].suit()], cx + cw / 2, cy + ch - 11, col);
                }
                if (i == curBest) c.outline(dx - 1, cy - 1, dw + 2, ch + 2, Gfx.GOLD);
            }
            if (names) {
                c.textCentered(c.fit(players.get(i), cw + 6), cx + cw / 2, cy + ch + 2,
                        i == curBest ? Gfx.GOLD : Gfx.MUTED);
            }
        }
        c.unscissor();
    }
}
