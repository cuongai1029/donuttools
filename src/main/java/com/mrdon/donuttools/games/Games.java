package com.mrdon.donuttools.games;

import java.util.List;
import java.util.Random;

public final class Games {
    public interface Factory {
        Match create(List<String> players, Random rnd);
    }

    public record Info(String id, String name, String category, String blurb, int minPlayers,
                       int color, Factory factory) {}

    private static final int C_TEAM = 0xFFE5604D, C_RACE = 0xFF4DA3FF, C_ELIM = 0xFFB05CFF,
            C_DUEL = 0xFFFFB347, C_LUCK = 0xFF4DDB9A;

    public static final List<Info> ALL = List.of(
            new Info("tug", "Tug of War", "Teams", "Two teams pull the rope. The winning team's MVP takes the prize.", 2, C_TEAM, TugMatch::new),
            new Info("horse", "Horse Race", "Races", "Everyone saddles up. First across the line wins.", 2, C_RACE, (p, r) -> new RaceMatch(RaceMatch.HORSE, p, r)),
            new Info("duck", "Duck Derby", "Races", "A river full of ducks, one champion.", 2, C_RACE, (p, r) -> new RaceMatch(RaceMatch.DUCK, p, r)),
            new Info("rocket", "Rocket Race", "Races", "Rockets that keep accelerating. Wild finishes.", 2, C_RACE, (p, r) -> new RaceMatch(RaceMatch.ROCKET, p, r)),
            new Info("snail", "Snail Marathon", "Races", "Slow, tense and surprisingly close.", 2, C_RACE, (p, r) -> new RaceMatch(RaceMatch.SNAIL, p, r)),
            new Info("battle", "Battle Royale", "Elimination", "Fighters are knocked out every round. Last one standing wins.", 2, C_ELIM, (p, r) -> new EliminationMatch(EliminationMatch.Kind.BATTLE, p, r)),
            new Info("potato", "Hot Potato", "Elimination", "Pass the potato. Whoever holds it when it blows is out.", 2, C_ELIM, (p, r) -> new EliminationMatch(EliminationMatch.Kind.POTATO, p, r)),
            new Info("chairs", "Musical Chairs", "Elimination", "The music stops, someone has no chair.", 2, C_ELIM, (p, r) -> new EliminationMatch(EliminationMatch.Kind.CHAIRS, p, r)),
            new Info("redlight", "Red Light, Green Light", "Elimination", "Move on green, freeze on red. Movers are out.", 2, C_ELIM, (p, r) -> new EliminationMatch(EliminationMatch.Kind.REDLIGHT, p, r)),
            new Info("lava", "Floor is Lava", "Elimination", "The lava keeps rising. Not everybody makes it.", 2, C_ELIM, (p, r) -> new EliminationMatch(EliminationMatch.Kind.LAVA, p, r)),
            new Info("dice", "Dice Duel", "Duels", "Knockout bracket. Highest roll advances.", 2, C_DUEL, (p, r) -> new BracketMatch(BracketMatch.Kind.DICE, p, r)),
            new Info("coin", "Coin Flip", "Duels", "Heads or tails, bracket style.", 2, C_DUEL, (p, r) -> new BracketMatch(BracketMatch.Kind.COIN, p, r)),
            new Info("rps", "Rock Paper Scissors", "Duels", "The classic, as a knockout tournament.", 2, C_DUEL, (p, r) -> new BracketMatch(BracketMatch.Kind.RPS, p, r)),
            new Info("arm", "Arm Wrestling", "Duels", "Strongest arm in the server.", 2, C_DUEL, (p, r) -> new BracketMatch(BracketMatch.Kind.ARM, p, r)),
            new Info("sumo", "Sumo Ring", "Duels", "Push your rival out of the ring.", 2, C_DUEL, (p, r) -> new BracketMatch(BracketMatch.Kind.SUMO, p, r)),
            new Info("plinko", "Plinko", "Luck", "Every player drops a ball. Highest slot wins.", 2, C_LUCK, PlinkoMatch::new),
            new Info("slots", "Lucky Slots", "Luck", "Three reels, one name. Jackpot!", 2, C_LUCK, SlotsMatch::new),
            new Info("highcard", "High Card", "Luck", "Everyone draws a card. Highest card wins.", 2, C_LUCK, HighCardMatch::new),
            new Info("number", "Lucky Number", "Luck", "Guess the secret number. Closest wins.", 2, C_LUCK, LuckyNumberMatch::new),
            new Info("treasure", "Treasure Hunt", "Luck", "Everyone digs a tile. Closest to the treasure wins.", 2, C_LUCK, TreasureMatch::new)
    );

    private Games() {}

    public static Info byId(String id) {
        for (Info i : ALL) if (i.id().equals(id)) return i;
        return ALL.get(0);
    }
}
