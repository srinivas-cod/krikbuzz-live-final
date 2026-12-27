package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.MatchDtos.*;
import com.krikbuzz.live.model.Delivery;
import com.krikbuzz.live.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping
    public List<MatchSummaryResponse> listMatches() {
        return matchService.listMatches();
    }

    @GetMapping("/{matchId}")
    public MatchSummaryResponse getMatch(@PathVariable String matchId) {
        return matchService.getMatch(matchId);
    }

    @GetMapping("/{matchId}/deliveries")
    public List<Delivery> getDeliveries(
            @PathVariable String matchId,
            @RequestParam(defaultValue = "0") long afterSeq
    ) {
        return matchService.getDeliveries(matchId, afterSeq);
    }

    @GetMapping("/{matchId}/balls")
    public java.util.Map<String, List<Delivery>> getBalls(
            @PathVariable String matchId,
            @RequestParam(defaultValue = "0") long since
    ) {
        return java.util.Map.of("balls", matchService.getDeliveries(matchId, since));
    }

    @PostMapping("/{matchId}/simulate")
    public ResponseEntity<Delivery> simulateDelivery(@PathVariable String matchId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matchService.recordDelivery(
                matchId,
                new RecordDeliveryRequest(1, com.krikbuzz.live.model.ExtraType.NONE, 0, false, null, null, null, null, null, null)
        ));
    }

    @PostMapping
    public ResponseEntity<MatchSummaryResponse> createMatch(@Valid @RequestBody CreateMatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matchService.createMatch(request));
    }

    @PostMapping("/{matchId}/deliveries")
    public ResponseEntity<Delivery> recordDelivery(
            @PathVariable String matchId,
            @Valid @RequestBody RecordDeliveryRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matchService.recordDelivery(matchId, request));
    }

    @PatchMapping("/{matchId}/status")
    public MatchSummaryResponse updateStatus(
            @PathVariable String matchId,
            @Valid @RequestBody UpdateMatchStatusRequest request
    ) {
        return matchService.updateStatus(matchId, request);
    }

    @PostMapping("/{matchId}/innings/second")
    public MatchSummaryResponse startSecondInnings(
            @PathVariable String matchId,
            @Valid @RequestBody StartSecondInningsRequest request
    ) {
        return matchService.startSecondInnings(matchId, request);
    }
}
