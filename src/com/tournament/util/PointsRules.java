package com.tournament.util;

/**
 * Centralises game-specific win-point rules.
 * Uses equalsIgnoreCase so game names from RankManager (title case)
 * and those stored in the DB match regardless of capitalisation.
 */
public class PointsRules {

    /**
     * Returns the points awarded to the winner of a single match
     * based on the tournament's game.
     */
    public static int getWinPoints(String game) {
        if (game == null)
            return 3;
        String g = game.trim();

        // FPS / tactical shooters
        if (g.equalsIgnoreCase("Valorant") || g.equalsIgnoreCase("VALORANT")) {
            return 1; // VCT Championship points: 1 pt per match win
        } else if (g.equalsIgnoreCase("Counter-Strike 2") || g.equalsIgnoreCase("CS2")) {
            return 3; // ESL Pro League / Standard Group Stage sets 3 pts for series win
        } else if (g.equalsIgnoreCase("Overwatch") || g.equalsIgnoreCase("Overwatch 2")) {
            return 1; // Overwatch League awarded 1 League Point per match win
        }

        // Battle Royale
        if (g.equalsIgnoreCase("Fortnite")) {
            return 65; // FNCS placement points award 65 points for a 1st place Victory Royale
        } else if (g.equalsIgnoreCase("PUBG: Battlegrounds")
                || g.equalsIgnoreCase("PUBG PC") || g.equalsIgnoreCase("PUBG Mobile")
                || g.equalsIgnoreCase("PUBG") || g.equalsIgnoreCase("Warzone")) {
            return 10; // PUBG SUPER global ruleset awards 10 placement points for a WWCD
        }

        // MOBA
        if (g.equalsIgnoreCase("League of Legends") || g.equalsIgnoreCase("LoL")) {
            return 1; // LCS/LEC/LCK regular season standings use 1 pt per match win
        } else if (g.equalsIgnoreCase("Dota 2") || g.equalsIgnoreCase("Dota")) {
            return 3; // Generic series win
        }

        // Sports / casual
        if (g.equalsIgnoreCase("FIFA") || g.equalsIgnoreCase("Rocket League")) {
            return 3; // Standard 3 points for a win
        }

        // Default Generic System: 3 points for a win
        return 3;
    }
}
