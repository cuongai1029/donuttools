package com.mrdon.donuttools;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Decides when a priced item is NOT a purchase, so the buy warning must stay quiet:
 * your own /sell listings, collecting/cancelling/retrieving your items, your own inventory...
 */
public final class SafetyFilter {
    /** After typing /sell, clicks are ignored for this long. */
    private static final long SELL_WINDOW_MS = 10_000;

    private static final String[] TITLE_SKIP = {
            "order", "your listing", "my listing", "your items", "expired", "collect", "claim",
            "ender chest", "enderchest", "ender", "shulker", "barrel", "backpack", "inventory",
            "stash", "storage", "vault", "chest", "your auction", "my auction", "my items",
            "your sales", "my sales", "your sell", "unsold", "listed items", "active listing",
            "your active", "sell menu", "sell items", "sell gui", "ah sell"
    };

    private static final String[] LORE_SKIP = {
            "click to collect", "to collect", "collect all", "click to claim", "to claim",
            "delivered", "your order", "this order", "fill order", "fill this", "deliver",
            "click to cancel", "to cancel", "click to remove", "to remove", "click to retrieve",
            "to retrieve", "retrieve", "click to take back", "take back", "to unlist", "unlist",
            "cancel listing", "remove listing", "end listing", "cancel sale", "cancel auction",
            "your item", "listed by you", "you are selling", "currently selling",
            "being sold by you", "click to reclaim", "to reclaim", "reclaim", "click to return",
            "to return", "return item", "withdraw", "pull back"
    };

    private static final Pattern TITLE_SELL = Pattern.compile("(?<![a-z])sell(?![a-z])");

    // Small-caps letters used by some servers' GUI titles -> plain letters.
    private static final String SC_FROM = "\u1D00\u0299\u1D04\u1D05\u1D07\uA730\u0262\u029C\u026A\u1D0A\u1D0B\u029F\u1D0D\u0274\u1D0F\u1D18\u01EB\u0280\uA731\u1D1B\u1D1C\u1D20\u1D21\u028F\u1D22";
    private static final String SC_TO = "abcdefghijklmnopqrstuvwyz";

    private static volatile long sellCmdAt = 0;

    private SafetyFilter() {}

    public static void noteSellCommand() {
        sellCmdAt = System.currentTimeMillis();
    }

    public static String norm(String s) {
        if (s == null) return "";
        String t = s.replaceAll("\u00A7.", "").toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            int k = SC_FROM.indexOf(c);
            sb.append(k >= 0 && k < SC_TO.length() ? SC_TO.charAt(k) : c);
        }
        return sb.toString();
    }

    /** Returns a reason string when the click must be ignored, or null when it is a normal purchase. */
    public static String skipReason(Minecraft mc, Screen screen, Slot slot, String tooltipText) {
        if (slot.container instanceof Inventory) return "own-inventory";

        String title = norm(screen.getTitle().getString());
        if (TITLE_SELL.matcher(title).find()) return "title:sell";
        for (String s : TITLE_SKIP) {
            if (title.contains(s)) return "title:" + s;
        }

        String lore = norm(tooltipText);
        for (String s : LORE_SKIP) {
            if (lore.contains(s)) return "lore:" + s;
        }
        if (soldByMe(mc, lore)) return "lore:own-listing";

        if (System.currentTimeMillis() - sellCmdAt < SELL_WINDOW_MS) return "sell-command";
        return null;
    }

    private static boolean soldByMe(Minecraft mc, String lore) {
        if (mc.getUser() == null) return false;
        String me = mc.getUser().getName();
        if (me == null || me.isEmpty()) return false;
        Pattern p = Pattern.compile(
                "(?:seller|sold by|listed by|owner|owned by|by|from|player)\\s*[:\\-]?\\s*"
                        + Pattern.quote(me.toLowerCase(Locale.ROOT)) + "(?![a-z0-9_])");
        return p.matcher(lore).find();
    }
}
