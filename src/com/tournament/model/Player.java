package com.tournament.model;

public class Player {
    private int id;
    private String name;
    private String game;
    private int skillLevel;

    public Player() {
    }

    public Player(int id, String name, String game, int skillLevel) {
        this.id = id;
        this.name = name;
        this.game = game;
        this.skillLevel = skillLevel;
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

    public int getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(int skillLevel) {
        this.skillLevel = skillLevel;
    }

    @Override
    public String toString() {
        return name + " (" + game + ")";
    }
}
