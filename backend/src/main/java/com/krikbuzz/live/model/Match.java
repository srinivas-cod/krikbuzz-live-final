package com.krikbuzz.live.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "matches")
public class Match {
    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "team_a", nullable = false, length = 64)
    private String teamA;

    @Column(name = "team_b", nullable = false, length = 64)
    private String teamB;

    @Column(nullable = false, length = 255)
    private String venue;

    @Column(name = "total_overs", nullable = false)
    private int totalOvers;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MatchStatus status;

    @Column(name = "current_innings", nullable = false)
    private int currentInnings;

    @Column(name = "batting_team", nullable = false, length = 64)
    private String battingTeam;

    @Column(name = "bowling_team", nullable = false, length = 64)
    private String bowlingTeam;

    @Column(name = "innings1_runs", nullable = false)
    private int innings1Runs;

    @Column(name = "innings1_wickets", nullable = false)
    private int innings1Wickets;

    @Column(name = "innings1_legal_balls", nullable = false)
    private int innings1LegalBalls;

    @Column(name = "innings2_runs", nullable = false)
    private int innings2Runs;

    @Column(name = "innings2_wickets", nullable = false)
    private int innings2Wickets;

    @Column(name = "innings2_legal_balls", nullable = false)
    private int innings2LegalBalls;

    @Column(nullable = false, length = 128)
    private String striker;

    @Column(name = "non_striker", nullable = false, length = 128)
    private String nonStriker;

    @Column(name = "current_bowler", nullable = false, length = 128)
    private String currentBowler;

    @Column(name = "last_sequence", nullable = false)
    private long lastSequence;

    @Column(name = "result_summary", length = 255)
    private String resultSummary;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Match() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTeamA() { return teamA; }
    public void setTeamA(String teamA) { this.teamA = teamA; }

    public String getTeamB() { return teamB; }
    public void setTeamB(String teamB) { this.teamB = teamB; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public int getTotalOvers() { return totalOvers; }
    public void setTotalOvers(int totalOvers) { this.totalOvers = totalOvers; }

    public MatchStatus getStatus() { return status; }
    public void setStatus(MatchStatus status) { this.status = status; }

    public int getCurrentInnings() { return currentInnings; }
    public void setCurrentInnings(int currentInnings) { this.currentInnings = currentInnings; }

    public String getBattingTeam() { return battingTeam; }
    public void setBattingTeam(String battingTeam) { this.battingTeam = battingTeam; }

    public String getBowlingTeam() { return bowlingTeam; }
    public void setBowlingTeam(String bowlingTeam) { this.bowlingTeam = bowlingTeam; }

    public int getInnings1Runs() { return innings1Runs; }
    public void setInnings1Runs(int innings1Runs) { this.innings1Runs = innings1Runs; }

    public int getInnings1Wickets() { return innings1Wickets; }
    public void setInnings1Wickets(int innings1Wickets) { this.innings1Wickets = innings1Wickets; }

    public int getInnings1LegalBalls() { return innings1LegalBalls; }
    public void setInnings1LegalBalls(int innings1LegalBalls) { this.innings1LegalBalls = innings1LegalBalls; }

    public int getInnings2Runs() { return innings2Runs; }
    public void setInnings2Runs(int innings2Runs) { this.innings2Runs = innings2Runs; }

    public int getInnings2Wickets() { return innings2Wickets; }
    public void setInnings2Wickets(int innings2Wickets) { this.innings2Wickets = innings2Wickets; }

    public int getInnings2LegalBalls() { return innings2LegalBalls; }
    public void setInnings2LegalBalls(int innings2LegalBalls) { this.innings2LegalBalls = innings2LegalBalls; }

    public String getStriker() { return striker; }
    public void setStriker(String striker) { this.striker = striker; }

    public String getNonStriker() { return nonStriker; }
    public void setNonStriker(String nonStriker) { this.nonStriker = nonStriker; }

    public String getCurrentBowler() { return currentBowler; }
    public void setCurrentBowler(String currentBowler) { this.currentBowler = currentBowler; }

    public long getLastSequence() { return lastSequence; }
    public void setLastSequence(long lastSequence) { this.lastSequence = lastSequence; }

    public String getResultSummary() { return resultSummary; }
    public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public int getCurrentRuns() {
        return currentInnings == 1 ? innings1Runs : innings2Runs;
    }

    public int getCurrentWickets() {
        return currentInnings == 1 ? innings1Wickets : innings2Wickets;
    }

    public int getCurrentLegalBalls() {
        return currentInnings == 1 ? innings1LegalBalls : innings2LegalBalls;
    }

    public int getCurrentOverNumber() {
        return (getCurrentLegalBalls() / 6) + 1;
    }

    public String formatOvers(int legalBalls) {
        return (legalBalls / 6) + "." + (legalBalls % 6);
    }

    public String getCurrentOversFormatted() {
        return formatOvers(getCurrentLegalBalls());
    }

    public double getCurrentRunRate() {
        int balls = getCurrentLegalBalls();
        if (balls == 0) return 0.0;
        return Math.round(((getCurrentRuns() * 6.0) / balls) * 100.0) / 100.0;
    }

    public Integer getTarget() {
        if (currentInnings == 2) {
            return innings1Runs + 1;
        }
        return null;
    }
}
