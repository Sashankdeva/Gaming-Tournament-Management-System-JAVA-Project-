package com.tournament.util;

import com.tournament.dao.PlayerDAO;
import com.tournament.dao.TeamDAO;
import com.tournament.dao.TournamentDAO;
import com.tournament.dao.UserDAO;
import com.tournament.model.Player;
import com.tournament.model.Team;
import com.tournament.model.Tournament;
import com.tournament.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ProperSeeder {

    private static final String[] GAMES_TEAM_ONLY = {
            "Valorant", "Counter-Strike 2", "League of Legends", "Dota 2", "Overwatch"
    };

    private static final String[] GAMES_BOTH = {
            "Fortnite", "PUBG PC"
    };

    private static final String[] ALL_GAMES = {
            "Valorant", "Counter-Strike 2", "League of Legends", "Dota 2", "Overwatch", "Fortnite", "PUBG PC"
    };

    private static final String[] ADJECTIVES = { "Fierce", "Silent", "Neon", "Shadow", "Crimson", "Void", "Quantum",
            "Cyber", "Dark", "Frost" };
    private static final String[] NOUNS = { "Wolf", "Strike", "Blade", "Storm", "Phoenix", "Pulse", "Wraith", "Vortex",
            "Raider", "Rift" };

    public static void main(String[] args) {
        System.out.println("=== Starting Proper Data Generation ===\n");

        clearData();

        UserDAO userDAO = new UserDAO();
        PlayerDAO playerDAO = new PlayerDAO();
        TeamDAO teamDAO = new TeamDAO();
        TournamentDAO tournamentDAO = new TournamentDAO();
        Random rand = new Random();

        // 1. Create 50 Users
        System.out.println("--- Creating 50 Users ---");
        List<User> allUsers = new ArrayList<>();

        // Let's add the original users plus 45 new requested users
        String[][] INITIAL_ACCOUNTS = {
                { "AceStrike", "Xtq7#mPz" }, { "BlazeCrafter", "K9w!dRn2" },
                { "CyberVortex", "pL3$jWs8" }, { "DarkPulse", "nQ5@yHm4" },
                { "EchoWarden", "vR7&cBk1" }, { "FrostPeak", "gT2#oMx9" },
                { "GlitchMaster", "fU6!pNy3" }, { "HyperBlade", "sW8@kZv5" },
                { "IonDrifter", "hJ4#tGq7" }, { "JoltRaider", "bN1$eXm6" },
                { "KineticRush", "mZ9!rDw2" }, { "LunarSerpent", "cQ5@jPk8" },
                { "MirageKnight", "xV7&oLn4" }, { "NebulaCraft", "yT3#fBq1" },
                { "OmegaForce", "dR8!mHx5" }, { "PhantomCoil", "uS2@wZv9" },
                { "QuantumFang", "lK6#nGy3" }, { "RiftWarden", "pJ4$cTm7" },
                { "SolarProwler", "gX1!kNq5" }, { "ThermalFox", "bM9@jRw2" },
                { "UltraShard", "oZ7#vDs8" }, { "VoidHarvest", "hQ3$yLp4" },
                { "WarpClash", "eT6!fKv1" }, { "XenonDrift", "aR5@mBx9" },
                { "YellowSerpent", "wN2#qGy6" }, { "ZenithPulse", "vD8!cJm3" },
                { "AlphaReaper", "iS4$bFq7" }, { "BetaSpectre", "tL1@nXw5" },
                { "CrystalGlitch", "kO9#oZv2" }, { "DeltaWraith", "qH6!wRp8" },
                // Newly added accounts
                { "storm_rider", "Storm456" }, { "alphaWolf", "Wolf7891" },
                { "cyber_knight", "Cyber123" }, { "pixelHero", "Pixel456" },
                { "darkSlayer", "Slayer98" }, { "turboGamer", "Turbo777" },
                { "night_sniper", "Sniper321" }, { "omegaX", "Omega567" },
                { "ironPlayer", "Iron999" }, { "titanGamer", "Titan222" },
                { "novaHunter", "Nova654" }, { "rapidFire", "Rapid123" },
                { "ghost_mode", "Ghost987" }, { "arenaKing", "King4567" },
                { "dragonSlay", "Dragon12" }, { "cyberGhost", "Cyber567" },
                { "flameRider", "Flame432" }, { "quantumX", "Quantum9" },
                { "mysticGamer", "Mystic77" }, { "frostKnight", "Frost234" },
                { "echoSniper", "Echo999" }, { "venomStrike", "Venom123" },
                { "astroPlayer", "Astro888" }, { "zeroHero", "Zero321" },
                { "pixelWarrior", "Pixel654" }, { "darkKnightX", "Knight456" },
                { "blazeHunter", "Blaze987" }, { "novaStrike", "Nova111" },
                { "ironShadow", "Iron321" }, { "stormBlazer", "Storm888" },
                { "ghostSniper", "Ghost555" }, { "titanStrike", "Titan777" },
                { "cyberTitan", "Cyber444" }, { "rapidShadow", "Rapid654" },
                { "venomHunter", "Venom789" }, { "dragonKnight", "Dragon333" },
                { "pixelSniper", "Pixel222" }, { "alphaStrike", "Alpha999" },
                { "omegaKnight", "Omega321" }, { "frostHunter", "Frost888" },
                { "mysticShadow", "Mystic444" }, { "astroKnight", "Astro666" },
                { "quantumHunter", "Quantum555" }, { "blazeShadow", "Blaze222" },
                { "stormHunter", "Storm999" },
                // 150 New Entries
                { "ShadowHunter", "Shadow123" }, { "NovaWarrior", "Nova456" },
                { "BlazeKnight", "Blaze789" }, { "IronPhantom", "Iron321" },
                { "CyberTitan", "Cyber654" }, { "StormSniper", "Storm987" },
                { "FrostRider", "Frost111" }, { "AlphaDragon", "Alpha222" },
                { "PixelGuardian", "Pixel333" }, { "MysticSlayer", "Mystic444" },
                { "DarkVortex", "Vortex555" }, { "ThunderFury", "Thunder666" },
                { "QuantumKnight", "Quantum777" }, { "VenomHunter", "Venom888" },
                { "AstroBlazer", "Astro999" }, { "GhostReaper", "Ghost1234" },
                { "TitanCrusher", "Titan2345" }, { "OmegaShadow", "Omega3456" },
                { "RapidFalcon", "Rapid4567" }, { "InfernoRider", "Inferno5678" },
                { "PhantomStrike", "Phantom6789" }, { "CyberHunter", "Cyber7891" },
                { "BlazeSpecter", "Blaze8912" }, { "StormGuardian", "Storm9123" },
                { "DragonFury", "Dragon1023" }, { "NovaStriker", "Nova2134" },
                { "FrostPhantom", "Frost3245" }, { "ShadowFalcon", "Shadow4356" },
                { "IronHunter", "Iron5467" }, { "MysticBlazer", "Mystic6578" },
                { "PixelKnight", "Pixel7689" }, { "GhostVortex", "Ghost8790" },
                { "ThunderKnight", "Thunder9901" }, { "VenomRider", "Venom1011" },
                { "QuantumBlaze", "Quantum2022" }, { "AlphaHunter", "Alpha3033" },
                { "StormPhantom", "Storm4044" }, { "TitanShadow", "Titan5055" },
                { "CyberFalcon", "Cyber6066" }, { "InfernoHunter", "Inferno7077" },
                { "NovaGuardian", "Nova8088" }, { "BlazeFalcon", "Blaze9099" },
                { "DarkHunter", "Dark1112" }, { "OmegaRider", "Omega1213" },
                { "RapidShadow", "Rapid1415" }, { "PhantomBlaze", "Phantom1617" },
                { "DragonKnight", "Dragon1819" }, { "GhostStriker", "Ghost2021" },
                { "MysticFalcon", "Mystic2223" }, { "StormDragon", "Storm2425" },
                { "IronFalcon", "Iron2627" }, { "VenomBlaze", "Venom2829" },
                { "QuantumHunter", "Quantum3031" }, { "ShadowDragon", "Shadow3233" },
                { "FrostKnight", "Frost3435" }, { "NovaPhantom", "Nova3637" },
                { "PixelFalcon", "Pixel3839" }, { "AlphaBlaze", "Alpha4041" },
                { "StormFalcon", "Storm4243" }, { "GhostHunter", "Ghost4445" },
                { "InfernoKnight", "Inferno4647" }, { "CyberPhantom", "Cyber4849" },
                { "TitanFalcon", "Titan5051" }, { "RapidHunter", "Rapid5253" },
                { "MysticDragon", "Mystic5455" }, { "VenomPhantom", "Venom5657" },
                { "QuantumFalcon", "Quantum5859" }, { "BlazeHunter", "Blaze6061" },
                { "NovaKnight", "Nova6263" }, { "ShadowBlaze", "Shadow6465" },
                { "StormKnight", "Storm6667" }, { "GhostFalcon", "Ghost6869" },
                { "InfernoFalcon", "Inferno7071" }, { "TitanBlaze", "Titan7273" },
                { "CyberDragon", "Cyber7475" }, { "RapidFalconX", "Rapid7677" },
                { "MysticHunter", "Mystic7879" }, { "VenomKnight", "Venom8081" },
                { "QuantumShadow", "Quantum8283" }, { "BlazeDragon", "Blaze8485" },
                { "NovaFalcon", "Nova8687" }, { "ShadowKnight", "Shadow8889" },
                { "StormBlaze", "Storm9091" }, { "GhostDragon", "Ghost9293" },
                { "InfernoHunterX", "Inferno9495" }, { "TitanKnight", "Titan9697" },
                { "CyberBlaze", "Cyber9899" }, { "RapidDragon", "Rapid1001" },
                { "MysticKnight", "Mystic1002" }, { "VenomFalcon", "Venom1003" },
                { "QuantumDragon", "Quantum1004" }, { "BlazeKnightX", "Blaze1005" },
                { "NovaHunterX", "Nova1006" }, { "ShadowFalconX", "Shadow1007" },
                { "StormKnightX", "Storm1008" }, { "GhostKnight", "Ghost1009" },
                { "InfernoDragon", "Inferno1010" }, { "TitanHunter", "Titan1011" },
                { "CyberFalconX", "Cyber1012" }, { "RapidKnight", "Rapid1013" },
                { "MysticFalconX", "Mystic1014" }, { "VenomDragon", "Venom1015" },
                { "QuantumKnightX", "Quantum1016" }, { "BlazeFalconX", "Blaze1017" },
                { "NovaDragon", "Nova1018" }, { "ShadowHunterX", "Shadow1019" },
                { "StormDragonX", "Storm1020" }, { "GhostFalconX", "Ghost1021" },
                { "InfernoKnightX", "Inferno1022" }, { "TitanDragon", "Titan1023" },
                { "CyberKnight", "Cyber1024" }, { "RapidShadowX", "Rapid1025" },
                { "MysticDragonX", "Mystic1026" }, { "VenomHunterX", "Venom1027" },
                { "QuantumFalconX", "Quantum1028" }, { "BlazeDragonX", "Blaze1029" },
                { "NovaFalconX", "Nova1030" }, { "ShadowKnightX", "Shadow1031" },
                { "StormFalconX", "Storm1032" }, { "GhostDragonX", "Ghost1033" },
                { "InfernoFalconX", "Inferno1034" }, { "TitanFalconX", "Titan1035" },
                { "CyberDragonX", "Cyber1036" }, { "RapidDragonX", "Rapid1037" },
                { "MysticKnightX", "Mystic1038" }, { "VenomFalconX", "Venom1039" },
                { "QuantumDragonX", "Quantum1040" }, { "BlazeHunterX", "Blaze1041" },
                { "NovaKnightX", "Nova1042" }, { "ShadowDragonX", "Shadow1043" },
                { "StormHunterX", "Storm1044" }, { "GhostHunterX", "Ghost1045" },
                { "InfernoHunterY", "Inferno1046" }, { "TitanKnightX", "Titan1047" },
                { "CyberKnightX", "Cyber1048" }, { "RapidKnightX", "Rapid1049" },
                { "MysticHunterX", "Mystic1050" }, { "VenomKnightX", "Venom1051" },
                { "QuantumHunterX", "Quantum1052" }, { "BlazeKnightY", "Blaze1053" }
        };

        // Remove duplicates internally
        List<String> seenIds = new ArrayList<>();

        for (String[] acc : INITIAL_ACCOUNTS) {
            if (seenIds.contains(acc[0]))
                continue;
            seenIds.add(acc[0]);

            User u = new User();
            u.setUserId(acc[0]);
            u.setPassword(acc[1]);
            u.setRole("USER");
            userDAO.registerUser(u);

            // Re-fetch to get correct auto-incremented DB ID
            u = userDAO.getUserByUserId(acc[0]);
            allUsers.add(u);
        }

        // Add 20 more random users
        for (int i = 0; i < 20; i++) {
            String username = ADJECTIVES[rand.nextInt(ADJECTIVES.length)] +
                    NOUNS[rand.nextInt(NOUNS.length)] +
                    (10 + rand.nextInt(90));
            String password = "Pass" + (1000 + rand.nextInt(9000)) + "!";

            if (seenIds.contains(username))
                continue;
            seenIds.add(username);

            User u = new User();
            u.setUserId(username);
            u.setPassword(password);
            u.setRole("USER");
            userDAO.registerUser(u);

            // Re-fetch to get correct auto-incremented DB ID
            u = userDAO.getUserByUserId(username);
            allUsers.add(u);
        }

        System.out.println("Created 50 valid user accounts.\n");

        // 2. Create Player Profiles (Using valid exact ranks per game)
        System.out.println("--- Creating Player Profiles ---");
        List<Player> allPlayers = new ArrayList<>();

        for (User user : allUsers) {
            // Assign 1 to 2 random games per user to ensure rich data
            int gamesCount = 1 + rand.nextInt(2);
            List<String> userGames = new ArrayList<>();

            for (int i = 0; i < gamesCount; i++) {
                String game = ALL_GAMES[rand.nextInt(ALL_GAMES.length)];
                if (!userGames.contains(game)) {
                    userGames.add(game);

                    List<String> exactRanks = RankManager.getExactRanks(game);
                    // Pick a random rank (skipping 'Unranked' at index 0 mostly)
                    int rankIndex = exactRanks.size() > 1 ? 1 + rand.nextInt(exactRanks.size() - 1) : 0;
                    String rank = exactRanks.get(rankIndex);

                    Player p = new Player();
                    p.setUserId(user.getId());
                    p.setName(user.getUserId());
                    p.setGame(game);
                    p.setSkillLevel(rank);

                    playerDAO.addPlayer(p);
                    playerDAO.updatePlayerPoints(p.getId(), 500 + rand.nextInt(4500));
                    allPlayers.add(p);
                }
            }
        }
        System.out.println("Created " + allPlayers.size() + " player profiles with EXACT ranks.\n");

        // 3. Create Teams
        System.out.println("--- Creating Teams ---");
        Map<String, List<Player>> playersByGame = new HashMap<>();
        for (Player p : allPlayers) {
            playersByGame.computeIfAbsent(p.getGame(), k -> new ArrayList<>()).add(p);
        }

        List<Team> createdTeams = new ArrayList<>();
        int teamCounter = 1;

        for (String game : ALL_GAMES) {
            List<Player> gamePlayers = playersByGame.getOrDefault(game, new ArrayList<>());
            Collections.shuffle(gamePlayers);

            int index = 0;
            while (index < gamePlayers.size()) {
                // Determine sensible team size based on game
                int desiredSize;
                if (game.equals("Valorant") || game.equals("Counter-Strike 2") || game.equals("League of Legends")
                        || game.equals("Dota 2") || game.equals("Overwatch")) {
                    desiredSize = 5;
                } else {
                    // Fortnite / PUBG
                    desiredSize = 2 + rand.nextInt(3); // 2, 3, or 4
                }

                if (index + desiredSize <= gamePlayers.size()) {
                    Team t = new Team(0, "Team " + ADJECTIVES[rand.nextInt(ADJECTIVES.length)] + teamCounter++, game);
                    t.setWins(rand.nextInt(10));
                    teamDAO.addTeam(t);
                    t.setPoints(1000 + rand.nextInt(4000));
                    teamDAO.updateTeamPoints(t.getId(), t.getPoints());

                    for (int i = 0; i < desiredSize; i++) {
                        Player p = gamePlayers.get(index + i);
                        teamDAO.addPlayerToTeam(t.getId(), p.getId());
                    }
                    createdTeams.add(t);
                    index += desiredSize;
                } else {
                    // Not enough players left to form a full team for this game
                    break;
                }
            }
        }
        System.out.println("Created " + createdTeams.size() + " teams for various games.\n");

        // 4. Create Tournaments
        System.out.println("--- Creating Tournaments ---");

        // Create 4 Team-only tournaments
        for (int i = 0; i < 4; i++) {
            String game = GAMES_TEAM_ONLY[rand.nextInt(GAMES_TEAM_ONLY.length)];
            List<String> exactRanks = RankManager.getBasicRanks(game); // use basic for min required
            String minRank = exactRanks.size() > 2 ? exactRanks.get(1 + rand.nextInt(exactRanks.size() / 2))
                    : "Unranked";

            Tournament t = new Tournament();
            t.setName(game + " Major " + (i + 1));
            t.setGame(game);
            t.setType("Team");
            t.setMinSkillLevel(minRank);
            t.setStatus("Upcoming");
            tournamentDAO.addTournament(t);
            System.out.println("Created Team Tourney: " + t.getName());

            int count = 0;
            for (Team team : createdTeams) {
                if (team.getGame().equals(game) && count < 8) {
                    tournamentDAO.addParticipant(t.getId(), team.getId());
                    count++;
                }
            }
        }

        // Create 2 Solo tournaments (Only for Fortnite or PUBG PC)
        for (int i = 0; i < 2; i++) {
            String game = GAMES_BOTH[rand.nextInt(GAMES_BOTH.length)];
            List<String> exactRanks = RankManager.getBasicRanks(game);
            String minRank = exactRanks.size() > 2 ? exactRanks.get(1 + rand.nextInt(exactRanks.size() / 2))
                    : "Unranked";

            Tournament t = new Tournament();
            t.setName(game + " Cash Cup " + (i + 1));
            t.setGame(game);
            t.setType("Solo");
            t.setMinSkillLevel(minRank);
            t.setStatus("Upcoming");
            tournamentDAO.addTournament(t);
            System.out.println("Created Solo Tourney: " + t.getName());

            int count = 0;
            List<Player> eligible = playersByGame.getOrDefault(game, new ArrayList<>());
            Collections.shuffle(eligible);
            for (Player p : eligible) {
                if (count < 16) {
                    tournamentDAO.addParticipant(t.getId(), p.getId());
                    count++;
                }
            }
        }

        System.out.println("\n=== Generation Complete ===");
    }

    private static void clearData() {
        System.out.println("Clearing old data to ensure clean generation...");
        try (Connection conn = DatabaseConnection.getConnection()) {
            String[] tables = { "matches", "tournament_participants", "team_players", "tournaments", "teams", "players",
                    "users" };
            for (String t : tables) {
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM " + t)) {
                    stmt.executeUpdate();
                }
            }
            // Reset auto-increments
            for (String t : tables) {
                try (PreparedStatement stmt = conn.prepareStatement("ALTER TABLE " + t + " AUTO_INCREMENT = 1")) {
                    stmt.executeUpdate();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
