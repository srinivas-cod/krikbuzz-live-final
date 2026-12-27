package com.krikbuzz.live.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class PredictionDtos {
    public record SubmitPredictionRequest(
            @Min(1) @Max(2) int innings,
            @Min(1) @Max(50) int over,
            @NotBlank @Pattern(regexp = "^(0-5|6-10|11\\+)$", message = "bucket must be one of: 0-5, 6-10, 11+") String bucket
    ) {}

    public record LeaderboardEntry(
            int rank,
            String userId,
            String username,
            int totalPoints,
            int settledCount,
            int exactHits
    ) {}
}
