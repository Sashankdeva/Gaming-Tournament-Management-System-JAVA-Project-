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
import java.sql.SQLException;
import java.util.*;

/**
 * DataInjector — Scaled-up clean seed.
 * Generates 400+ users, 600+ player profiles, 10+ teams per game, and tournaments.
 */
public class DataInjector {

    private static final String[] ALL_GAMES = {
            "Valorant", "Counter-Strike 2", "League of Legends",
            "Dota 2", "Overwatch", "Fortnite", "PUBG PC"
    };
    private static final String[] TEAM_ONLY_GAMES = {
            "Valorant", "Counter-Strike 2", "League of Legends", "Dota 2", "Overwatch"
    };
    private static final String[] SOLO_GAMES = { "Fortnite", "PUBG PC" };

    // 150 named accounts from the user's request
    private static final String[][] NAMED_ACCOUNTS = {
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

    // Word banks for auto-generated user names
    private static final String[] PREFIXES = {
            "Alpha", "Beta", "Omega", "Shadow", "Neon", "Cyber", "Ghost", "Storm",
            "Blaze", "Frost", "Iron", "Dark", "Nova", "Void", "Rapid", "Mystic",
            "Titan", "Venom", "Inferno", "Quantum", "Pixel", "Dragon", "Phoenix",
            "Stealth", "Thunder", "Hyper", "Turbo", "Ultra", "Prime", "Apex",
            "Eagle", "Silent", "Crystal", "Solar", "Lunar", "Astro", "Rogue"
    };
    private static final String[] SUFFIXES = {
            "Wolf", "Blade", "Strike", "Sniper", "Rider", "Hunter", "Crusher",
            "Specter", "Falcon", "Knight", "Guardian", "Warrior", "Slayer", "Raider",
            "Phantom", "Reaper", "Fury", "Vortex", "Bringer", "Runner", "Claw",
            "Fang", "Edge", "Force", "Pulse", "Drift", "Surge", "Clash", "Renegade"
    };

    public static void main(String[] args) {
        System.out.println("=== Starting Scaled Data Injection ===\n");

        clearAllData();

        UserDAO userDAO = new UserDAO();
        PlayerDAO playerDAO = new PlayerDAO();
        TeamDAO teamDAO = new TeamDAO();
        TournamentDAO tournamentDAO = new TournamentDAO();
        Random rand = new Random();

        // ── 1. Create Users ──────────────────────────────────────────────────
        System.out.println("[1/5] Creating users...");
        List<User> allUsers = new ArrayList<>();
        Set<String> seenUsernames = new LinkedHashSet<>();

        // Insert the 150 named accounts first
        for (String[] acc : NAMED_ACCOUNTS) {
            if (seenUsernames.contains(acc[0])) continue;
            seenUsernames.add(acc[0]);
            User u = new User();
            u.setUserId(acc[0]);
            u.setPassword(acc[1]);
            u.setRole("USER");
            userDAO.registerUser(u);
            u = userDAO.getUserByUserId(acc[0]);
            if (u != null) allUsers.add(u);
        }

        // Auto-generate 300+ more unique users
        int attempts = 0;
        while (seenUsernames.size() < 450 && attempts < 2000) {
            attempts++;
            String username = PREFIXES[rand.nextInt(PREFIXES.length)]
                    + SUFFIXES[rand.nextInt(SUFFIXES.length)]
                    + (10 + rand.nextInt(990));
            if (seenUsernames.contains(username)) continue;
            seenUsernames.add(username);

            String password = "Pass" + (1000 + rand.nextInt(9000)) + "!";
            User u = new User();
            u.setUserId(username);
            u.setPassword(password);
            u.setRole("USER");
            userDAO.registerUser(u);
            u = userDAO.getUserByUserId(username);
            if (u != null) allUsers.add(u);
        }
        System.out.println("   Created " + allUsers.size() + " users.\n");

        // ── 2. Create Player Profiles ────────────────────────────────────────
        System.out.println("[2/5] Creating player profiles...");
        List<Player> allPlayers = new ArrayList<>();
        Map<String, List<Player>> playersByGame = new HashMap<>();

        for (User user : allUsers) {
            // Each user registers in 2-3 games to maximise coverage
            List<String> chosenGames = new ArrayList<>(Arrays.asList(ALL_GAMES));
            Collections.shuffle(chosenGames, rand);
            int gameCount = 2 + rand.nextInt(2); // 2 or 3 games

            for (int i = 0; i < gameCount && i < chosenGames.size(); i++) {
                String game = chosenGames.get(i);
                List<String> exactRanks = RankManager.getExactRanks(game);
                int rankIdx = exactRanks.size() > 1 ? 1 + rand.nextInt(exactRanks.size() - 1) : 0;
                String rank = exactRanks.get(rankIdx);

                Player p = new Player();
                p.setUserId(user.getId());
                p.setName(user.getUserId());
                p.setGame(game);
                p.setSkillLevel(rank);

                playerDAO.addPlayer(p);
                playerDAO.updatePlayerPoints(p.getId(), 500 + rand.nextInt(4500));
                allPlayers.add(p);
                playersByGame.computeIfAbsent(game, k -> new ArrayList<>()).add(p);
            }
        }
        System.out.println("   Created " + allPlayers.size() + " player profiles.");
        for (String g : ALL_GAMES) {
            System.out.println("     " + g + ": " + playersByGame.getOrDefault(g, List.of()).size() + " players");
        }
        System.out.println();

        // ── 3. Create Teams ──────────────────────────────────────────────────
        System.out.println("[3/5] Creating teams...");
        List<Team> allTeams = new ArrayList<>();
        String[] adjectives = {
                "Fierce", "Silent", "Neon", "Shadow", "Crimson", "Void", "Quantum",
                "Dark", "Frost", "Iron", "Blazing", "Thunder", "Omega", "Hyper",
                "Turbo", "Ultra", "Prime", "Storm", "Phantom", "Inferno"
        };
        String[] nouns = {
                "Wolves", "Strike", "Blades", "Storm", "Phoenix", "Pulse", "Raiders",
                "Vortex", "Rift", "Falcons", "Dragons", "Titans", "Ghosts", "Knights",
                "Hunters", "Crushers", "Renegades", "Sentinels", "Guardians", "Vipers"
        };
        int teamCounter = 1;

        for (String game : ALL_GAMES) {
            List<Player> gamePlayers = new ArrayList<>(playersByGame.getOrDefault(game, new ArrayList<>()));
            Collections.shuffle(gamePlayers, rand);

            int teamSize = switch (game) {
                case "Valorant", "Counter-Strike 2", "League of Legends", "Dota 2", "Overwatch" -> 5;
                default -> 4; // Fortnite, PUBG PC
            };

            int teamsForGame = 0;
            int index = 0;
            while (index + teamSize <= gamePlayers.size()) {
                String teamName = adjectives[rand.nextInt(adjectives.length)] + " "
                        + nouns[rand.nextInt(nouns.length)] + " " + teamCounter++;
                Team t = new Team(0, teamName, game, rand.nextInt(20), false, 1000 + rand.nextInt(4000));
                teamDAO.addTeam(t);
                teamDAO.updateTeamPoints(t.getId(), t.getPoints());

                for (int i = 0; i < teamSize; i++) {
                    teamDAO.addPlayerToTeam(t.getId(), gamePlayers.get(index + i).getId());
                }
                allTeams.add(t);
                index += teamSize;
                teamsForGame++;
            }
            System.out.println("   " + game + ": " + teamsForGame + " teams");
        }
        System.out.println("   Total: " + allTeams.size() + " teams.\n");

        // ── 4. Create Tournaments ────────────────────────────────────────────
        System.out.println("[4/5] Creating tournaments...");
        int tourneyCount = 0;

        for (String game : TEAM_ONLY_GAMES) {
            List<String> basicRanks = RankManager.getBasicRanks(game);
            String minRank = basicRanks.size() > 2 ? basicRanks.get(1 + rand.nextInt(basicRanks.size() / 2)) : "Unranked";

            Tournament t = new Tournament();
            t.setName(game + " Open Championship");
            t.setGame(game);
            t.setType("Team");
            t.setMinSkillLevel(minRank);
            t.setStatus("Upcoming");
            tournamentDAO.addTournament(t);

            int enrolled = 0;
            for (Team team : allTeams) {
                if (team.getGame().equals(game) && enrolled < 16) {
                    tournamentDAO.addParticipant(t.getId(), team.getId());
                    enrolled++;
                }
            }
            System.out.println("   Team tournament: " + t.getName() + " (" + enrolled + " teams enrolled)");
            tourneyCount++;
        }

        for (String game : SOLO_GAMES) {
            List<String> basicRanks = RankManager.getBasicRanks(game);
            String minRank = basicRanks.size() > 2 ? basicRanks.get(1 + rand.nextInt(basicRanks.size() / 2)) : "Unranked";

            Tournament t = new Tournament();
            t.setName(game + " Solo Cup");
            t.setGame(game);
            t.setType("Solo");
            t.setMinSkillLevel(minRank);
            t.setStatus("Upcoming");
            tournamentDAO.addTournament(t);

            List<Player> eligible = new ArrayList<>(playersByGame.getOrDefault(game, new ArrayList<>()));
            Collections.shuffle(eligible, rand);
            int enrolled = 0;
            for (Player p : eligible) {
                if (enrolled >= 32) break;
                tournamentDAO.addParticipant(t.getId(), p.getId());
                enrolled++;
            }
            System.out.println("   Solo tournament:  " + t.getName() + " (" + enrolled + " players enrolled)");
            tourneyCount++;
        }
        System.out.println();

        // ── 5. Restore Admin ─────────────────────────────────────────────────
        System.out.println("[5/5] Restoring admin account...");
        try (Connection conn = DatabaseConnection.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT IGNORE INTO admin (user_id, password) VALUES ('admin', 'admin')");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (userDAO.getUserByUserId("admin") == null) {
            User admin = new User();
            admin.setUserId("admin");
            admin.setPassword("admin");
            admin.setRole("ADMIN");
            admin.setPasskey("1234");
            userDAO.registerUser(admin);
        }
        System.out.println("   Admin ready (userId: admin, password: admin)\n");

        System.out.println("=== ✅ Injection Complete ===");
        System.out.println("   Users:       " + allUsers.size());
        System.out.println("   Players:     " + allPlayers.size());
        System.out.println("   Teams:       " + allTeams.size());
        System.out.println("   Tournaments: " + tourneyCount);
    }

    private static void clearAllData() {
        System.out.println("[0/5] Wiping existing data...");
        try (Connection conn = DatabaseConnection.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String t : new String[] {
                    "matches", "tournament_participants", "team_players",
                    "tournaments", "teams", "players", "users", "admin"
            }) {
                stmt.execute("TRUNCATE TABLE " + t);
            }
            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
            System.out.println("   All tables cleared.\n");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
