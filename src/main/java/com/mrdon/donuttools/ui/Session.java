package com.mrdon.donuttools.ui;

import com.mrdon.donuttools.games.Games;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** State that survives opening/closing the menu (not saved to disk). */
public final class Session {
    public static final int PAGE_HOME = 0, PAGE_PICK = 1, PAGE_SETUP = 2;

    private static final Pattern JOIN = Pattern.compile("(?i)!join\\s+([A-Za-z0-9_.]{2,24})");
    private static final int MAX_PLAYERS = 200;

    public static final List<String> players = new ArrayList<>();
    public static final List<String> history = new ArrayList<>();
    public static boolean listening = true;
    public static boolean announce = true;
    public static boolean prizeMoney = false;
    public static String prize = "";
    public static String gameId = null;
    public static int tab = 1;
    public static int page = PAGE_HOME;

    private Session() {}

    public static Games.Info game() {
        if (gameId == null) return null;
        for (Games.Info i : Games.ALL) if (i.id().equals(gameId)) return i;
        return null;
    }

    public static boolean addPlayer(String name) {
        if (name == null) return false;
        String n = name.trim();
        if (!n.matches("[A-Za-z0-9_.]{2,24}") || players.size() >= MAX_PLAYERS) return false;
        for (String p : players) if (p.equalsIgnoreCase(n)) return false;
        players.add(n);
        return true;
    }

    public static void removePlayer(String name) {
        players.removeIf(p -> p.equalsIgnoreCase(name));
    }

    /** Called for every chat/system message: "!join <IGN>" adds a player. */
    public static void onChat(String message) {
        if (!listening || message == null) return;
        Matcher m = JOIN.matcher(message);
        while (m.find()) addPlayer(m.group(1));
    }

    public static String prizeDisplay() {
        String t = prize == null ? "" : prize.trim();
        if (t.isEmpty()) return "Mystery prize";
        if (prizeMoney) return t.startsWith("$") ? t : "$" + t.toUpperCase(Locale.ROOT);
        return t;
    }

    public static void addHistory(String line) {
        history.add(0, line);
        while (history.size() > 8) history.remove(history.size() - 1);
    }
}
