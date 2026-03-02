package com.tournament.util;

import java.util.*;

public class RankManager {
    private static final Map<String, List<String>> basicRanks = new LinkedHashMap<>();
    private static final Map<String, List<String>> exactRanks = new LinkedHashMap<>();

    static {
        // Valorant
        basicRanks.put("Valorant", Arrays.asList("Unranked", "Iron", "Bronze", "Silver", "Gold", "Platinum", "Diamond",
                "Ascendant", "Immortal", "Radiant"));
        exactRanks.put("Valorant",
                Arrays.asList("Unranked", "Iron 1", "Iron 2", "Iron 3", "Bronze 1", "Bronze 2", "Bronze 3", "Silver 1",
                        "Silver 2", "Silver 3", "Gold 1", "Gold 2", "Gold 3", "Platinum 1", "Platinum 2", "Platinum 3",
                        "Diamond 1", "Diamond 2", "Diamond 3", "Ascendant 1", "Ascendant 2", "Ascendant 3",
                        "Immortal 1", "Immortal 2", "Immortal 3", "Radiant"));

        // CS2
        basicRanks.put("Counter-Strike 2", Arrays.asList("Unranked", "Silver", "Gold Nova", "Master Guardian",
                "Distinguished Master Guardian", "Legendary Eagle", "Supreme Master First Class", "Global Elite"));
        exactRanks.put("Counter-Strike 2",
                Arrays.asList("Unranked", "Silver I", "Silver II", "Silver III", "Silver IV", "Silver Elite",
                        "Silver Elite Master", "Gold Nova I", "Gold Nova II", "Gold Nova III", "Gold Nova Master",
                        "Master Guardian I", "Master Guardian II", "Master Guardian Elite",
                        "Distinguished Master Guardian", "Legendary Eagle", "Legendary Eagle Master",
                        "Supreme Master First Class", "Global Elite"));

        // LoL
        basicRanks.put("League of Legends", Arrays.asList("Unranked", "Iron", "Bronze", "Silver", "Gold", "Platinum",
                "Emerald", "Diamond", "Master", "Grandmaster", "Challenger"));
        exactRanks.put("League of Legends",
                Arrays.asList("Unranked", "Iron IV", "Iron III", "Iron II", "Iron I", "Bronze IV", "Bronze III",
                        "Bronze II", "Bronze I", "Silver IV", "Silver III", "Silver II", "Silver I", "Gold IV",
                        "Gold III", "Gold II", "Gold I", "Platinum IV", "Platinum III", "Platinum II", "Platinum I",
                        "Emerald IV", "Emerald III", "Emerald II", "Emerald I", "Diamond IV", "Diamond III",
                        "Diamond II", "Diamond I", "Master", "Grandmaster", "Challenger"));

        // Fortnite
        basicRanks.put("Fortnite",
                Arrays.asList("Unranked", "Open League", "Contender League", "Champion League", "Unreal"));
        exactRanks.put("Fortnite",
                Arrays.asList("Unranked", "Open League I", "Open League II", "Open League III", "Contender League I",
                        "Contender League II", "Contender League III", "Champion League I", "Champion League II",
                        "Champion League III", "Unreal"));

        // Dota 2
        basicRanks.put("Dota 2", Arrays.asList("Unranked", "Herald", "Guardian", "Crusader", "Archon", "Legend",
                "Ancient", "Divine", "Immortal"));
        exactRanks.put("Dota 2", Arrays.asList("Unranked", "Herald 1", "Herald 2", "Herald 3", "Herald 4", "Herald 5",
                "Guardian 1", "Guardian 2", "Guardian 3", "Guardian 4", "Guardian 5", "Crusader 1", "Crusader 2",
                "Crusader 3", "Crusader 4", "Crusader 5", "Archon 1", "Archon 2", "Archon 3", "Archon 4", "Archon 5",
                "Legend 1", "Legend 2", "Legend 3", "Legend 4", "Legend 5", "Ancient 1", "Ancient 2", "Ancient 3",
                "Ancient 4", "Ancient 5", "Divine 1", "Divine 2", "Divine 3", "Divine 4", "Divine 5", "Immortal"));

        // Overwatch
        basicRanks.put("Overwatch", Arrays.asList("Unranked", "Bronze", "Silver", "Gold", "Platinum", "Diamond",
                "Master", "Grandmaster", "Top 500"));
        exactRanks.put("Overwatch",
                Arrays.asList("Unranked", "Bronze 5", "Bronze 4", "Bronze 3", "Bronze 2", "Bronze 1", "Silver 5",
                        "Silver 4", "Silver 3", "Silver 2", "Silver 1", "Gold 5", "Gold 4", "Gold 3", "Gold 2",
                        "Gold 1", "Platinum 5", "Platinum 4", "Platinum 3", "Platinum 2", "Platinum 1", "Diamond 5",
                        "Diamond 4", "Diamond 3", "Diamond 2", "Diamond 1", "Master 5", "Master 4", "Master 3",
                        "Master 2", "Master 1", "Grandmaster 5", "Grandmaster 4", "Grandmaster 3", "Grandmaster 2",
                        "Grandmaster 1", "Top 500"));

        // PUBG PC
        basicRanks.put("PUBG PC", Arrays.asList("Unranked", "Bronze", "Silver", "Gold", "Platinum", "Diamond", "Crown",
                "Ace", "Conqueror"));
        exactRanks.put("PUBG PC",
                Arrays.asList("Unranked", "Bronze 5", "Bronze 4", "Bronze 3", "Bronze 2", "Bronze 1", "Silver 5",
                        "Silver 4", "Silver 3", "Silver 2", "Silver 1", "Gold 5", "Gold 4", "Gold 3", "Gold 2",
                        "Gold 1", "Platinum 5", "Platinum 4", "Platinum 3", "Platinum 2", "Platinum 1", "Diamond 5",
                        "Diamond 4", "Diamond 3", "Diamond 2", "Diamond 1", "Crown 5", "Crown 4", "Crown 3", "Crown 2",
                        "Crown 1", "Ace", "Conqueror"));
    }

    public static List<String> getGames() {
        return new ArrayList<>(basicRanks.keySet());
    }

    public static List<String> getBasicRanks(String game) {
        return basicRanks.getOrDefault(game, Arrays.asList("Unranked"));
    }

    public static List<String> getExactRanks(String game) {
        return exactRanks.getOrDefault(game, Arrays.asList("Unranked"));
    }

    public static boolean meetsRequirement(String game, String playerExactRank, String minBasicRank) {
        if ("Unranked".equals(minBasicRank) || "Any".equals(minBasicRank))
            return true;
        if ("Unranked".equals(playerExactRank))
            return false;

        List<String> basics = getBasicRanks(game);

        if (basics == null || basics.isEmpty())
            return true;

        int requiredBasicIndex = basics.indexOf(minBasicRank);

        if (requiredBasicIndex <= 0)
            return true;

        int playerBasicEquivIndex = -1;

        for (int i = basics.size() - 1; i >= 0; i--) {
            String basic = basics.get(i);
            if (playerExactRank.contains(basic) || playerExactRank.startsWith(basic)) {
                playerBasicEquivIndex = i;
                break;
            }
        }

        if (playerBasicEquivIndex >= requiredBasicIndex) {
            return true;
        }

        return false;
    }
}
