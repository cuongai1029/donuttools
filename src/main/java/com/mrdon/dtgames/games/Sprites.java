package com.mrdon.dtgames.games;

import java.util.Locale;
import java.util.Map;

/** Original 8x8 pixel art: one icon per game, a character face per player, and the donut mascot. */
public final class Sprites {
    private Sprites() {}

    private static final Map<String, String[]> ICONS = Map.ofEntries(
        e("tug", "........", "rr....bb", "rr....bb", "ttttwttt", "rr.r..bb", "r..r.b.b", "........", "........"),
        e("horse", ".....n..", "....nnn.", "...knwnn", "...knn..", "nnnnnn..", "knnnnn..", ".n..n...", ".k..k..."),
        e("duck", "....yy..", "...yykoo", "...yyy..", "y..yyy..", "yyyyyy..", ".yyyy...", "bbbbbbbb", ".b.b.b.."),
        e("rocket", "...ww...", "..wwww..", "..wbbw..", "..wbbw..", ".rwwwwr.", "rrwwwwrr", "...oo...", "...yy..."),
        e("snail", "........", "..ttt...", ".tnnnt..", ".tntnt.k", ".tnnnt.g", "..ttt.gg", "gggggggg", "........"),
        e("battle", "......ww", ".....ww.", "....ww..", ".y.ww...", "..yw....", "..ny....", ".n..y...", "n......."),
        e("potato", "......o.", ".....y..", "..nnk...", ".nnnnnn.", "nnknnnnn", "nnnnnknn", ".nnnnnn.", "..nnnn.."),
        e("chairs", ".n......", ".n......", ".n......", ".nnnnnn.", ".rrrrrr.", ".n....n.", ".n....n.", ".n....n."),
        e("redlight", "..kkkk..", "..krrk..", "..krrk..", "..kkkk..", "..kggk..", "..kggk..", "..kkkk..", "...kk..."),
        e("lava", "........", "...y....", "..yo..y.", "..oo.yo.", ".ooooooo", "rorrorro", "rrrrrrrr", "rrrrrrrr"),
        e("dice", "wwwwwww.", "wkwwwkw.", "wwwwwww.", "wwwkwww.", "wwwwwww.", "wkwwwkw.", "wwwwwww.", "........"),
        e("coin", "..yyyy..", ".yooooy.", "yooyyooy", "yoyooooy", "yoyooooy", "yooyyooy", ".yooooy.", "..yyyy.."),
        e("rps", "..ss....", ".ssss...", "sssss.s.", "sssssss.", "sssssss.", ".sssss..", "..bbb...", "..bbb..."),
        e("arm", "........", ".ss.....", ".sss....", "..ss.ss.", "..sssss.", "..sssss.", "bbbbb...", "bbbbb..."),
        e("sumo", "...kk...", "..ssss..", "..ksks..", ".ssssss.", "ssssssss", "ssrrrrss", ".ss..ss.", ".ss..ss."),
        e("plinko", "...rr...", "...rr...", "........", "..w..w..", "........", ".w..w..w", "........", "yybbggpp"),
        e("slots", "rrrrrrr.", "rwwwwwr.", "rwwwwwry", "ryrrwbry", "rwwwwwry", "rrrrrrrr", "rkkkkkr.", "rrrrrrr."),
        e("highcard", "wwwwww..", "wrwwww..", "wwrwrw..", "wrrrrw..", "wrrrrw..", "wwrrww..", "wwwrrw..", "wwwwww.."),
        e("number", "..bbbb..", ".bb..bb.", ".....bb.", "....bb..", "...bb...", "...bb...", "........", "...bb..."),
        e("treasure", "........", ".nnnnnn.", "nnnnnnnn", "yyyyyyyy", "nnnyynnn", "nnnkknnn", "nnnnnnnn", "........")
    );

    private static Map.Entry<String, String[]> e(String id, String... rows) {
        return Map.entry(id, rows);
    }

    private static int color(char ch) {
        return switch (ch) {
            case 'r' -> 0xFFE5484D;
            case 'b' -> 0xFF4DA3FF;
            case 'g' -> 0xFF5CD67A;
            case 'y' -> 0xFFFFD84D;
            case 'o' -> 0xFFFF9A3D;
            case 'n' -> 0xFF9A6438;
            case 't' -> 0xFFD9A066;
            case 's' -> 0xFFF2C29B;
            case 'p' -> 0xFFFF6FA5;
            case 'w' -> 0xFFF4F6FA;
            case 'k' -> 0xFF23242B;
            default -> 0;
        };
    }

    private static void rows(Canvas c, String[] art, int x, int y, int scale) {
        for (int r = 0; r < art.length; r++) {
            for (int i = 0; i < art[r].length(); i++) {
                int col = color(art[r].charAt(i));
                if (col != 0) c.rect(x + i * scale, y + r * scale, scale, scale, col);
            }
        }
    }

    public static void icon(Canvas c, String id, int x, int y, int scale) {
        String[] art = ICONS.get(id);
        if (art != null) rows(c, art, x, y, scale);
    }

    /** The same name always gets the same character (skin, hair and shirt). */
    public static void face(Canvas c, String name, int x, int y, int size) {
        if (c.skin(name, x, y, size)) return;
        int h = Math.floorMod(name.toLowerCase(Locale.ROOT).hashCode() * 31, 1 << 20);
        int[] skins = {0xFFF7D0AE, 0xFFE8B088, 0xFFC68660, 0xFF8D5A3B};
        int[] hairs = {0xFF2B2220, 0xFF7A4A24, 0xFFE8C252, 0xFFC8452D, 0xFF6A5ACD, 0xFFE9E9EF};
        int skin = skins[h % skins.length], hair = hairs[(h / 4) % hairs.length];
        int style = (h / 24) % 4;
        String[] base = switch (style) {
            case 0 -> new String[]{"hhhhhhhh", "hhhhhhhh", "hffffffh", "fkwffwkf", "ffffffff", "ffmmmmff", "cccccccc"};
            case 1 -> new String[]{"..hhhh..", "hhhhhhhh", "hhfffffh", "hkwffwkh", "hffffffh", "hffmmffh", "cccccccc"};
            case 2 -> new String[]{"cccccccc", "cccccccc", "hffffffh", "fkwffwkf", "ffffffff", "fffmmfff", "cccccccc"};
            default -> new String[]{"h.h.h.h.", "hhhhhhhh", "ffffffff", "fkkffkkf", "ffffffff", "ffmffmff", "cccccccc"};
        };
        int shirt = Gfx.playerColor(name);
        for (int r = 0; r < base.length; r++) {
            int y0 = y + r * size / base.length, y1 = y + (r + 1) * size / base.length;
            for (int i = 0; i < 8; i++) {
                int col = switch (base[r].charAt(i)) {
                    case 'h' -> hair;
                    case 'f' -> skin;
                    case 'k' -> 0xFF23242B;
                    case 'w' -> 0xFFFFFFFF;
                    case 'm' -> 0xFF9C3B3B;
                    case 'c' -> shirt;
                    default -> 0;
                };
                if (col != 0) c.fill(x + i * size / 8, y0, x + (i + 1) * size / 8, y1, col);
            }
        }
    }

    public static void donut(Canvas c, int x, int y, int scale) {
        rows(c, new String[]{"..pppp..", ".ppypbp.", "ppptpppp", "pgp..pyp", "ppp..ppp", "tpbppgpt", ".tttttt.", "..tttt.."}, x, y, scale);
    }
}
