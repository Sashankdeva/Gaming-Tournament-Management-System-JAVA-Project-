package com.tournament.model;

public class Tournament {
    private int id;
    private String name;
    private String game;
    private String type;
    private String status;
    private String minSkillLevel;

    public Tournament() {
    }

    public Tournament(int id, String name, String game, String type, String status, String minSkillLevel) {
        this.id = id;
        this.name = name;
        this.game = game;
        this.type = type;
        this.status = status;
        this.minSkillLevel = minSkillLevel;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMinSkillLevel() {
        return minSkillLevel;
    }

    public void setMinSkillLevel(String minSkillLevel) {
        this.minSkillLevel = minSkillLevel;
    }

    @Override
    public String toString() {
        return name + " (" + game + " - " + type + ")";
    }
}
