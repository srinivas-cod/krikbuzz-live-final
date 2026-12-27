package com.krikbuzz.live.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "predictions", uniqueConstraints = {
        @UniqueConstraint(name = "uq_prediction_user_over", columnNames = {"match_id", "innings", "over_number", "user_id"})
})
public class Prediction {
    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "match_id", nullable = false, length = 64)
    private String matchId;

    @Column(nullable = false)
    private int innings;

    @Column(name = "over_number", nullable = false)
    private int overNumber;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(nullable = false, length = 64)
    private String username;

    @Column(nullable = false, length = 16)
    private String bucket;

    @Column(name = "actual_runs")
    private Integer actualRuns;

    @Column(name = "actual_bucket", length = 16)
    private String actualBucket;

    @Column(nullable = false)
    private boolean settled;

    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Prediction() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public int getInnings() { return innings; }
    public void setInnings(int innings) { this.innings = innings; }

    public int getOverNumber() { return overNumber; }
    public void setOverNumber(int overNumber) { this.overNumber = overNumber; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }

    public Integer getActualRuns() { return actualRuns; }
    public void setActualRuns(Integer actualRuns) { this.actualRuns = actualRuns; }

    public String getActualBucket() { return actualBucket; }
    public void setActualBucket(String actualBucket) { this.actualBucket = actualBucket; }

    public boolean isSettled() { return settled; }
    public void setSettled(boolean settled) { this.settled = settled; }

    public int getPointsAwarded() { return pointsAwarded; }
    public void setPointsAwarded(int pointsAwarded) { this.pointsAwarded = pointsAwarded; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
