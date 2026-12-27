package com.krikbuzz.live.dto;

import com.krikbuzz.live.model.ExtraType;
import com.krikbuzz.live.model.MatchStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class MatchDtos {
    public record CreateMatchRequest(
            @NotBlank String title,
            @NotBlank String teamA,
            @NotBlank String teamB,
            @NotBlank String venue,
            @Min(1) @Max(50) int totalOvers,
            @NotBlank String striker,
            @NotBlank String nonStriker,
            @NotBlank String openingBowler
    ) {}

    public record UpdateMatchStatusRequest(
            @NotNull MatchStatus status,
            String resultSummary
    ) {}

    public record RecordDeliveryRequest(
            @Min(0) @Max(6) int runsOffBat,
            @NotNull ExtraType extraType,
            @Min(0) @Max(6) int extraRuns,
            boolean wicket,
            String wicketType,
            String dismissedPlayer,
            String nextBatsman,
            String nextBowler,
            String batsman,
            String bowler
    ) {}

    public record StartSecondInningsRequest(
            @NotBlank String striker,
            @NotBlank String nonStriker,
            @NotBlank String openingBowler
    ) {}

    public record MatchSummaryResponse(
            String id,
            String title,
            String teamA,
            String teamB,
            String venue,
            int totalOvers,
            MatchStatus status,
            int currentInnings,
            String battingTeam,
            String bowlingTeam,
            int innings1Runs,
            int innings1Wickets,
            String innings1Overs,
            int innings2Runs,
            int innings2Wickets,
            String innings2Overs,
            int currentRuns,
            int currentWickets,
            String currentOvers,
            int currentOverNumber,
            double currentRunRate,
            Integer target,
            String striker,
            String nonStriker,
            String currentBowler,
            long lastSequence,
            String resultSummary
    ) {}
}
