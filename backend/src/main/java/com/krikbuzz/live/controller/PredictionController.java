package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.PredictionDtos.LeaderboardEntry;
import com.krikbuzz.live.dto.PredictionDtos.SubmitPredictionRequest;
import com.krikbuzz.live.model.Prediction;
import com.krikbuzz.live.security.UserPrincipal;
import com.krikbuzz.live.service.PredictionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}")
public class PredictionController {
    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/predictions")
    public ResponseEntity<Prediction> submitPrediction(
            @PathVariable String matchId,
            @Valid @RequestBody SubmitPredictionRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(predictionService.submitPrediction(matchId, request, principal));
    }

    @GetMapping("/predictions/me")
    public List<Prediction> myPredictions(
            @PathVariable String matchId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return predictionService.getUserPredictions(matchId, principal.getId());
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> leaderboard(@PathVariable String matchId) {
        return predictionService.getLeaderboard(matchId);
    }
}
