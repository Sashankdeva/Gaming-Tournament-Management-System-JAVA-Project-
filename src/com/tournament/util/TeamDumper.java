package com.tournament.util;

import com.tournament.dao.PlayerDAO;
import com.tournament.dao.TeamDAO;
import com.tournament.model.Player;
import com.tournament.model.Team;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class TeamDumper {

    private static final String[] GAMES = {
            "Valorant", "Counter-Strike 2", "League of Legends", "Dota 2", "Overwatch", "Fortnite", "PUBG PC"
    };

    private static final String[] ADJECTIVES = { "Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot", "Golf",
            "Hotel", "India", "Juliett", "Kilo", "Lima", "Mike", "November", "Oscar", "Papa", "Quebec", "Romeo",
            "Sierra", "Tango", "Uniform", "Victor", "Whiskey", "X-ray", "Yankee", "Zulu" };
    private static final String[] NOUNS = { "Squad", "Legion", "Brigade", "Platoon", "Cartel", "Syndicate", "Alliance",
            "Empire", "Union", "Front" };

    public static void main(String[] args) {
        System.out.println("=== Dumping Additional Random Teams ===\n");

        PlayerDAO playerDAO = new PlayerDAO();
        TeamDAO teamDAO = new TeamDAO();
        Random rand = new Random();

        // Retrieve existing players
        List<Player> allPlayers = playerDAO.getAllPlayers();

        System.out.println("Found " + allPlayers.size() + " existing player profiles.");

        if (allPlayers.isEmpty()) {
            System.out.println("No players found. Please run ProperSeeder first.");
            return;
        }

        Map<String, List<Player>> playersByGame = new HashMap<>();
        for (Player p : allPlayers) {
            playersByGame.computeIfAbsent(p.getGame(), k -> new ArrayList<>()).add(p);
        }

        int teamsAdded = 0;
        int teamCounter = 1;

        // Generate a bunch of random teams for each game using existing random players.
        // We will randomly select 5-15 teams per game and grab a random combination of
        // players.
        for (String game : GAMES) {
            List<Player> gamePlayers = playersByGame.getOrDefault(game, new ArrayList<>());

            if (gamePlayers.size() < 2) {
                System.out.println("Not enough players for game: " + game + " to form arbitrary teams.");
                continue;
            }

            // Decide how many teams to spam
            int numberOfTeams = 10 + rand.nextInt(15); // Add 10-24 teams per game

            System.out.println("Generating " + numberOfTeams + " teams for " + game + "...");

            for (int i = 0; i < numberOfTeams; i++) {
                int teamSize;
                if (game.equals("Valorant") || game.equals("Counter-Strike 2") || game.equals("League of Legends")
                        || game.equals("Dota 2") || game.equals("Overwatch")) {
                    teamSize = 5;
                } else {
                    teamSize = 2 + rand.nextInt(3); // 2-4
                }

                // If not enough players to satisfy standard sizes, we just use however many
                // there are (up to Math.min(gamePlayers.size(), teamSize))
                int actualSize = Math.min(gamePlayers.size(), teamSize);

                Team t = new Team(0, ADJECTIVES[rand.nextInt(ADJECTIVES.length)] + " "
                        + NOUNS[rand.nextInt(NOUNS.length)] + " " + teamCounter++, game);
                t.setWins(rand.nextInt(50));
                teamDAO.addTeam(t);
                t.setPoints(rand.nextInt(10000));
                teamDAO.updateTeamPoints(t.getId(), t.getPoints());

                // Randomly pick unique players from gamePlayers
                Collections.shuffle(gamePlayers);
                for (int j = 0; j < actualSize; j++) {
                    teamDAO.addPlayerToTeam(t.getId(), gamePlayers.get(j).getId());
                }

                teamsAdded++;
            }
        }

        System.out
                .println("\nSuccessfully generated " + teamsAdded + " additional random teams using existing players!");
        System.out.println("No new user accounts were created.");
    }
}
