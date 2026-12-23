package com.mrdon.donuttools.ui;

import com.mrdon.donuttools.SafetyConfig;

public final class Theme {
    public static final String[] NAMES = {"Donut", "Ocean", "Mint", "Gold"};
    private static final int[][] PALETTE = {
            {0xFFFF6FA5, 0xFFB03A74},
            {0xFF4FC3F7, 0xFF1E6FA8},
            {0xFF5EE6A8, 0xFF1F9A6B},
            {0xFFFFC857, 0xFFC4851C}
    };

    public static final int BG = 0xF2141922;
    public static final int SIDEBAR = 0xFF10141B;
    public static final int CARD = 0xFF1A2030;
    public static final int CARD_HOVER = 0xFF222A3D;
    public static final int FIELD = 0xFF0E1218;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFF8D97AA;

    private Theme() {}

    public static int accent() { return PALETTE[SafetyConfig.accent][0]; }
    public static int accent2() { return PALETTE[SafetyConfig.accent][1]; }
    public static int accentOf(int i) { return PALETTE[i][0]; }
}
