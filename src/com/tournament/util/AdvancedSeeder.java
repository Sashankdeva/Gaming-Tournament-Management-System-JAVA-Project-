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
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AdvancedSeeder {

    private static final String[] GAMES = { "VALORANT", "Counter-Strike 2", "League of Legends", "Dota 2" };
    private static final String[] RANKS = { "Beginner", "Intermediate", "Advanced", "Pro" };

    // For new user generation
    private static final String[] ADJECTIVES = { "Fierce", "Silent", "Neon", "Shadow", "Crimson", "Void", "Quantum" };
    private static final String[] NOUNS = { "Wolf", "Strike", "Blade", "Storm", "Phoenix", "Pulse", "Wraith" };

    public static void main(String[] args) {
        System.out.println("=== Advanced Random Generation Started ===\n");

        UserDAO userDAO = new UserDAO();
        PlayerDAO playerDAO = new PlayerDAO();
        TeamDAO teamDAO = new TeamDAO();
        TournamentDAO tournamentDAO = new TournamentDAO();
        Random rand = new Random();

        List<User> allUsers = new ArrayList<>();
        int currentUserIdOffset = 0;

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM users WHERE role = 'USER'")) {
            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setUserId(rs.getString("user_id"));
                allUsers.add(u);
                if (u.getId() > currentUserIdOffset) {
                    currentUserIdOffset = u.getId();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        System.out.println("Found " + allUsers.size() + " existing users.");

        // If less than 50 users, create more
        int targetUsers = 50;
        int originalSize = allUsers.size();
        if (allUsers.size() < targetUsers) {
            System.out.println("\n--- Creating New Users ---");
            System.out.printf("%-5s  %-20s  %-15s%n", "ID", "Username", "Password");
            System.out.println("-".repeat(45));

            int needed = targetUsers - allUsers.size();
            for (int i = 0; i < needed; i++) {
                String username = ADJECTIVES[rand.nextInt(ADJECTIVES.length)] +
                        NOUNS[rand.nextInt(NOUNS.length)] +
                        (10 + rand.nextInt(90));

                // Simple random password
                String password = "Pass" + (1000 + rand.nextInt(9000)) + "!";

                User u = new User();
                u.setUserId(username);
                u.setPassword(password);
                u.setRole("USER");

                // Try registering
                try {
                    userDAO.registerUser(u);
                    allUsers.add(u);
                    System.out.printf("%-5d  %-20s  %-15s%n", u.getId(), username, password);
                } catch (Exception e) {
                    // Ignore duplicate errors and continue
                }
            }
            System.out.println("Created " + (allUsers.size() - originalSize) + " new users.\n");
        }

        // Create player profiles for ALL users
        System.out.println("--- Creating Player Profiles ---");
        List<Player> allPlayers = new ArrayList<>();
        for (User user : allUsers) {
            String game = GAMES[rand.nextInt(GAMES.length)];
            String rank = RANKS[rand.nextInt(RANKS.length)];

            if (!playerDAO.isPlayerRegisteredForGame(user.getId(), game)) {
                Player p = new Player();
                p.setUserId(user.getId());
                p.setName(user.getUserId());
                p.setGame(game);
                p.setSkillLevel(rank);

                playerDAO.addPlayer(p);
                // Also assign some points
                playerDAO.updatePlayerPoints(p.getId(), 500 + rand.nextInt(4500));
                allPlayers.add(p);
            } else {
                // Fetch the existing player
                List<Player> existing = playerDAO.getPlayersByUserId(user.getId());
                if (!existing.isEmpty()) {
                    allPlayers.add(existing.get(0));
                }
            }
        }
        System.out.println("Prepared player profiles for all users.\n");

        // Group players by game to create teams
        System.out.println("--- Creating Teams ---");
        Map<String, List<Player>> playersByGame = new HashMap<>();
        for (Player p : allPlayers) {
            playersByGame.computeIfAbsent(p.getGame(), k -> new ArrayList<>()).add(p);
        }

        List<Team> createdTeams = new ArrayList<>();
        int teamCounter = 1;
        for (Map.Entry<String, List<Player>> entry : playersByGame.entrySet()) {
            String game = entry.getKey();
            List<Player> gamePlayers = entry.getValue();
            Collections.shuffle(gamePlayers);

            // Group into teams of 3 to 5 players
            int index = 0;
            while (index < gamePlayers.size()) {
                int teamSize = 3 + rand.nextInt(3); // 3, 4, or 5
                if (index + teamSize > gamePlayers.size()) {
                    teamSize = gamePlayers.size() - index;
                }

                if (teamSize >= 2) { // Minimum 2 for a team
                    Team t = new Team(0, "Team " + ADJECTIVES[rand.nextInt(ADJECTIVES.length)] + teamCounter++, game);
                    t.setWins(rand.nextInt(10));
                    teamDAO.addTeam(t);
                    t.setPoints(1000 + rand.nextInt(4000));
                    teamDAO.updateTeamPoints(t.getId(), t.getPoints());

                    for (int i = 0; i < teamSize; i++) {
                        Player p = gamePlayers.get(index + i);
                        teamDAO.addPlayerToTeam(t.getId(), p.getId());
                    }
                    createdTeams.add(t);
                }
                index += teamSize;
            }
        }
        System.out.println("Created " + createdTeams.size() + " teams across different games.\n");

        // Create Tournaments
        System.out.println("--- Creating Tournaments ---");
        String[] types = { "Solo", "Team" };
        String[] formats = { "Single Elimination", "Round Robin" };

        for (int i = 0; i < 6; i++) {
            String game = GAMES[rand.nextInt(GAMES.length)];
            String type = types[rand.nextInt(types.length)];
            String rank = RANKS[rand.nextInt(RANKS.length)];

            Tournament t = new Tournament();
            t.setName(game + " " + type + " Championship " + (i + 1));
            t.setGame(game);
            t.setType(type);
            t.setMinSkillLevel(rank);
            t.setStatus("Upcoming");

            tournamentDAO.addTournament(t);
            System.out.println("Created Tournament: " + t.getName() + " (ID: " + t.getId() + ")");

            // Assign participants
            if (type.equals("Team")) {
                // Find teams for this game
                int participantsAdded = 0;
                for (Team team : createdTeams) {
                    if (team.getGame().equals(game) && participantsAdded < 8) {
                        tournamentDAO.addParticipant(t.getId(), team.getId());
                        participantsAdded++;
                    }
                }
            } else {
                // Find players for this game
                int participantsAdded = 0;
                for (Player p : allPlayers) {
                    if (p.getGame().equals(game) && participantsAdded < 16) {
                        tournamentDAO.addParticipant(t.getId(), p.getId());
                        participantsAdded++;
                    }
                }
            }
        }

        System.out.println("\n=== Generation Complete ===");
    }
}
