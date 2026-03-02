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
import java.sql.SQLException;
import java.util.Random;

public class DataInjector {

    public static void main(String[] args) {
        System.out.println("=== Starting Data Injection ===");

        clearExistingData();

        injectUsers();
        injectPlayers();
        injectTeams();
        injectTournaments();

        System.out.println("=== Data Injection Complete ===");
    }

    private static void clearExistingData() {
        System.out.println("[1/5] Clearing existing data...");
        try (Connection conn = DatabaseConnection.getConnection()) {
            String[] tables = { "matches", "team_players", "tournament_participants", "tournaments", "teams", "players",
                    "users" };
            for (String t : tables) {
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM " + t)) {
                    stmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void injectUsers() {
        System.out.println("[2/5] Injecting Users...");
        UserDAO userDAO = new UserDAO();

        // 10 Standard Users with gaming-inspired names
        String[] usernames = {
                "ShadowHunter", "CyberNinja", "PixelStorm",
                "NeonBlade", "FrostByte", "BlazeFury",
                "VoidWalker", "ThunderStrike", "IronPhoenix", "StealthWolf"
        };
        for (String name : usernames) {
            userDAO.registerUser(createUser(name, "pass123", "USER"));
        }
    }

    private static User createUser(String name, String pass, String role) {
        User u = new User();
        u.setUsername(name);
        u.setPassword(pass);
        u.setRole(role);
        return u;
    }

    private static void injectPlayers() {
        System.out.println("[3/5] Injecting Players...");
        PlayerDAO playerDAO = new PlayerDAO();
        Random rand = new Random(42); // Fixed seed for reproducibility

        String[] games = { "VALORANT", "Counter-Strike 2", "League of Legends", "Dota 2", "Fortnite",
                "PUBG: Battlegrounds" };
        String[] ranks = { "Beginner", "Intermediate", "Advanced", "Pro" };

        // Player names (realistic gamer tags)
        String[] playerNames = {
                "ShadowHunter", "CyberNinja", "PixelStorm", "NeonBlade", "FrostByte",
                "BlazeFury", "VoidWalker", "ThunderStrike", "IronPhoenix", "StealthWolf",
                "DarkMatter", "NovaFlare", "ArcticFox", "TitanRush", "GhostRecon",
                "OmegaWolf", "ElectraVolt", "ViperStrike", "SolarFlare", "NightHawk",
                "CrimsonBolt", "QuantumShift", "Demonslayer", "BlazeRunner", "IceBreaker",
                "PhantomEdge", "StormChaser", "MysticRogue", "DragonFist", "SilverBullet"
        };

        for (int i = 0; i < playerNames.length; i++) {
            Player p = new Player();
            p.setName(playerNames[i]);
            p.setGame(games[rand.nextInt(games.length)]);
            p.setSkillLevel(ranks[rand.nextInt(ranks.length)]);
            playerDAO.addPlayer(p);
            // Random points between 100-5000
            playerDAO.updatePlayerPoints(i + 1, 100 + rand.nextInt(4900));
        }
    }

    private static void injectTeams() {
        System.out.println("[4/5] Injecting Teams...");
        TeamDAO teamDAO = new TeamDAO();
        Random rand = new Random(42);
        String[] teamGames = { "VALORANT", "Counter-Strike 2", "League of Legends", "Dota 2" };

        // Realistic esports team names
        String[] teamNames = {
                "Cloud9", "Team Liquid", "FaZe Clan", "Fnatic", "G2 Esports",
                "NaVi", "Sentinels", "100 Thieves", "Evil Geniuses", "T1",
                "LOUD", "DRX", "OpTic Gaming", "Vitality", "Team Secret"
        };

        for (int i = 0; i < teamNames.length; i++) {
            String game = teamGames[rand.nextInt(teamGames.length)];
            Team t = new Team(i + 1, teamNames[i], game, rand.nextInt(50), false, 500 + rand.nextInt(4500));
            teamDAO.addTeam(t);
        }

        // Assign random players to teams (2-4 per team)
        for (int teamId = 1; teamId <= teamNames.length; teamId++) {
            int playersToAdd = 2 + rand.nextInt(3); // 2-4 players
            for (int j = 0; j < playersToAdd; j++) {
                int randomPlayerId = 1 + rand.nextInt(30);
                try {
                    teamDAO.addPlayerToTeam(teamId, randomPlayerId);
                } catch (Exception e) {
                    // Ignore duplicate entries
                }
            }
        }
    }

    private static void injectTournaments() {
        System.out.println("[5/5] Injecting Tournaments...");
        TournamentDAO tournamentDAO = new TournamentDAO();

        // VALORANT Tournaments
        addTournament(tournamentDAO, "VCT Champions 2026", "VALORANT", "Team", "Advanced", "Upcoming");
        addTournament(tournamentDAO, "VALORANT Solo Ranked Cup", "VALORANT", "Solo", "Intermediate", "Upcoming");

        // CS2 Tournaments
        addTournament(tournamentDAO, "CS2 Major Qualifier", "Counter-Strike 2", "Team", "Pro", "Upcoming");
        addTournament(tournamentDAO, "CS2 Open Ladder", "Counter-Strike 2", "Solo", "Beginner", "Upcoming");

        // League of Legends
        addTournament(tournamentDAO, "LoL Worlds 2026", "League of Legends", "Team", "Advanced", "Upcoming");

        // Dota 2
        addTournament(tournamentDAO, "The International 2026", "Dota 2", "Team", "Pro", "Upcoming");

        // Battle Royale
        addTournament(tournamentDAO, "Fortnite Cash Cup Series", "Fortnite", "Solo", "Intermediate", "Upcoming");
        addTournament(tournamentDAO, "PUBG Global Series", "PUBG: Battlegrounds", "Team", "Advanced", "Upcoming");
    }

    private static void addTournament(TournamentDAO dao, String name, String game, String type, String minSkill,
            String status) {
        Tournament t = new Tournament();
        t.setName(name);
        t.setGame(game);
        t.setType(type);
        t.setMinSkillLevel(minSkill);
        t.setStatus(status);
        dao.addTournament(t);
    }
}
