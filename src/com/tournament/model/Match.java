package com.tournament.model;

public class Match {
    private int id;
    private int tournamentId;
    private int participant1Id;
    private int participant2Id;
    private int participant1Score;
    private int participant2Score;
    private Integer winnerId;
    private String status;
    private int round;
    private Integer nextMatchId;
    private String matchDate;

    public Match() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(int tournamentId) {
        this.tournamentId = tournamentId;
    }

    public int getParticipant1Id() {
        return participant1Id;
    }

    public void setParticipant1Id(int participant1Id) {
        this.participant1Id = participant1Id;
    }

    public int getParticipant2Id() {
        return participant2Id;
    }

    public void setParticipant2Id(int participant2Id) {
        this.participant2Id = participant2Id;
    }

    public int getParticipant1Score() {
        return participant1Score;
    }

    public void setParticipant1Score(int participant1Score) {
        this.participant1Score = participant1Score;
    }

    public int getParticipant2Score() {
        return participant2Score;
    }

    public void setParticipant2Score(int participant2Score) {
        this.participant2Score = participant2Score;
    }

    public Integer getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(Integer winnerId) {
        this.winnerId = winnerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getRound() {
        return round;
    }

    public void setRound(int round) {
        this.round = round;
    }

    public Integer getNextMatchId() {
        return nextMatchId;
    }

    public void setNextMatchId(Integer nextMatchId) {
        this.nextMatchId = nextMatchId;
    }

    public String getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(String matchDate) {
        this.matchDate = matchDate;
    }
}
