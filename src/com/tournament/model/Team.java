package com.tournament.model;

public class Team {
    private int id;
    private String name;
    private String game;
    private int wins;
    private boolean isBanned;
    private int points;
    private String banReason;

    public Team(int id, String name, String game) {
        this.id = id;
        this.name = name;
        this.game = game;
        this.wins = 0;
        this.isBanned = false;
    }

    public Team(int id, String name, String game, int wins) {
        this.id = id;
        this.name = name;
        this.game = game;
        this.wins = wins;
        this.isBanned = false;
    }

    public Team(int id, String name, String game, int wins, boolean isBanned) {
        this.id = id;
        this.name = name;
        this.game = game;
        this.wins = wins;
        this.isBanned = isBanned;
    }

    public Team(int id, String name, String game, int wins, boolean isBanned, int points) {
        this.id = id;
        this.name = name;
        this.game = game;
        this.wins = wins;
        this.isBanned = isBanned;
        this.points = points;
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

    public boolean isBanned() {
        return isBanned;
    }

    public void setBanned(boolean banned) {
        isBanned = banned;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getBanReason() {
        return banReason;
    }

    public void setBanReason(String banReason) {
        this.banReason = banReason;
    }

    @Override
    public String toString() {
        return name;
    }
}
