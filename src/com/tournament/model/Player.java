package com.tournament.model;

public class Player {
    private int id;
    private int userId;
    private String name;
    private String game;
    private String skillLevel;
    private boolean isBanned;
    private int points;
    private String banReason;

    public Player() {
    }

    public Player(int id, String name, String game, String skillLevel) {
        this.id = id;
        this.userId = id;
        this.name = name;
        this.game = game;
        this.skillLevel = skillLevel;
        this.isBanned = false;
        this.points = 0;
    }

    public Player(int id, String name, String game, String skillLevel, boolean isBanned, int points) {
        this.id = id;
        this.userId = id;
        this.name = name;
        this.game = game;
        this.skillLevel = skillLevel;
        this.isBanned = isBanned;
        this.points = points;
    }

    public Player(int id, int userId, String name, String game, String skillLevel, boolean isBanned, int points) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.game = game;
        this.skillLevel = skillLevel;
        this.isBanned = isBanned;
        this.points = points;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public String getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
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
        return name + " (" + game + ")";
    }
}
