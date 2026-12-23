package com.mrdon.donuttools;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Money {
    private static final Pattern AMOUNT =
            Pattern.compile("^\\$?\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kmbtKMBT])?$");

    private Money() {}

    /** Parses "75m", "1.5b", "250k", "1,000". Returns 0 for "off"/"0" and NaN when invalid. */
    public static double parse(String text) {
        if (text == null) return Double.NaN;
        String t = text.trim();
        if (t.equalsIgnoreCase("off") || t.equals("0")) return 0;
        Matcher m = AMOUNT.matcher(t);
        if (!m.matches()) return Double.NaN;
        try {
            return Double.parseDouble(m.group(1).replace(",", "")) * multiplier(m.group(2));
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    public static double multiplier(String suffix) {
        if (suffix == null || suffix.isEmpty()) return 1;
        switch (Character.toLowerCase(suffix.charAt(0))) {
            case 'k': return 1e3;
            case 'm': return 1e6;
            case 'b': return 1e9;
            case 't': return 1e12;
            default: return 1;
        }
    }

    public static String format(double v) {
        if (v <= 0) return "off";
        if (v >= 1e12) return trim(v / 1e12) + "T";
        if (v >= 1e9) return trim(v / 1e9) + "B";
        if (v >= 1e6) return trim(v / 1e6) + "M";
        if (v >= 1e3) return trim(v / 1e3) + "K";
        return trim(v);
    }

    private static String trim(double d) {
        String s = String.format(Locale.ROOT, "%.2f", d);
        return s.replaceAll("\\.?0+$", "");
    }
}
