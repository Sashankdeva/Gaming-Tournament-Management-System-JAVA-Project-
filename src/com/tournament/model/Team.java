package com.tournament.model;

public class Team {
    private int id;
    private String name;
    private String game;
    private int wins;

    public Team() {
    }

    public Team(int id, String name, String game, int wins) {
        this.id = id;
        this.name = name;
        this.game = game;
        this.wins = wins;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGame() {
        return game;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    @Override
    public String toString() {
        return name;
    }
}
