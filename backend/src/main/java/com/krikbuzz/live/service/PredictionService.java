package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.PredictionDtos.LeaderboardEntry;
import com.krikbuzz.live.dto.PredictionDtos.SubmitPredictionRequest;
import com.krikbuzz.live.model.Delivery;
import com.krikbuzz.live.model.Match;
import com.krikbuzz.live.model.MatchStatus;
import com.krikbuzz.live.model.Prediction;
import com.krikbuzz.live.repository.DeliveryRepository;
import com.krikbuzz.live.repository.MatchRepository;
import com.krikbuzz.live.repository.PredictionRepository;
import com.krikbuzz.live.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class PredictionService {
    private static final List<String> BUCKETS = List.of("0-5", "6-10", "11+");

    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;
    private final DeliveryRepository deliveryRepository;
    private final MatchBroadcaster broadcaster;

    public PredictionService(
            PredictionRepository predictionRepository,
            MatchRepository matchRepository,
            DeliveryRepository deliveryRepository,
            MatchBroadcaster broadcaster
    ) {
        this.predictionRepository = predictionRepository;
        this.matchRepository = matchRepository;
        this.deliveryRepository = deliveryRepository;
        this.broadcaster = broadcaster;
    }

    public synchronized Prediction submitPrediction(String matchId, SubmitPredictionRequest request, UserPrincipal user) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NoSuchElementException("Match not found: " + matchId));

        if (match.getStatus() == MatchStatus.COMPLETED) {
            throw new IllegalStateException("Match is already completed");
        }
        if (request.over() > match.getTotalOvers()) {
            throw new IllegalArgumentException("Over number exceeds match total overs (" + match.getTotalOvers() + ")");
        }

        // Prevent predicting past innings
        if (request.innings() < match.getCurrentInnings()) {
            throw new IllegalStateException("Innings " + request.innings() + " is already completed");
        }

        // Lock rule: predictions lock once that over has started in the current innings
        if (request.innings() == match.getCurrentInnings()) {
            int ballsCompletedInInnings = match.getCurrentLegalBalls();
            int overStartBallThreshold = (request.over() - 1) * 6;
            if (ballsCompletedInInnings > overStartBallThreshold) {
                throw new IllegalStateException("Predictions for over " + request.over() + " are locked (over already started or completed)");
            }
        }

        // Strictly one prediction per fan per innings/over
        Optional<Prediction> existing = predictionRepository
                .findByMatchIdAndInningsAndOverNumberAndUserId(matchId, request.innings(), request.over(), user.getId());
        if (existing.isPresent()) {
            throw new IllegalStateException("Duplicate prediction: you already submitted a prediction for innings "
                    + request.innings() + ", over " + request.over());
        }

        Prediction prediction = new Prediction();
        prediction.setId(UUID.randomUUID().toString());
        prediction.setMatchId(matchId);
        prediction.setInnings(request.innings());
        prediction.setOverNumber(request.over());
        prediction.setUserId(user.getId());
        prediction.setUsername(user.getDisplayName());
        prediction.setBucket(request.bucket());
        prediction.setSettled(false);
        prediction.setPointsAwarded(0);
        prediction.setCreatedAt(Instant.now());

        return predictionRepository.save(prediction);
    }

    public synchronized void settleOver(String matchId, int innings, int overNumber) {
        List<Delivery> overDeliveries = deliveryRepository.findByMatchIdAndInningsAndOverNumber(matchId, innings, overNumber);
        int actualRuns = overDeliveries.stream().mapToInt(Delivery::getTotalRuns).sum();
        String actualBucket = toBucket(actualRuns);

        List<Prediction> preds = predictionRepository.findByMatchIdAndInningsAndOverNumber(matchId, innings, overNumber);
        if (preds.isEmpty()) return;

        for (Prediction p : preds) {
            if (p.isSettled()) continue;
            int predictedIdx = BUCKETS.indexOf(p.getBucket());
            int actualIdx = BUCKETS.indexOf(actualBucket);
            int diff = (predictedIdx >= 0 && actualIdx >= 0) ? Math.abs(predictedIdx - actualIdx) : 99;

            int points = 0;
            if (diff == 0) {
                points = 10; // exact bucket
            } else if (diff == 1) {
                points = 3;  // adjacent bucket
            }

            p.setActualRuns(actualRuns);
            p.setActualBucket(actualBucket);
            p.setPointsAwarded(points);
            p.setSettled(true);
            predictionRepository.save(p);
        }

        broadcaster.broadcastLeaderboard(matchId, getLeaderboard(matchId));
    }

    public static String toBucket(int runs) {
        if (runs <= 5) return "0-5";
        if (runs <= 10) return "6-10";
        return "11+";
    }

    public List<Prediction> getUserPredictions(String matchId, String userId) {
        return predictionRepository.findByMatchId(matchId).stream()
                .filter(p -> p.getUserId().equals(userId))
                .sorted(Comparator.comparingInt(Prediction::getInnings).thenComparingInt(Prediction::getOverNumber))
                .toList();
    }

    public List<LeaderboardEntry> getLeaderboard(String matchId) {
        List<Prediction> all = predictionRepository.findByMatchId(matchId);
        Map<String, int[]> stats = new HashMap<>(); // [totalPoints, settledCount, exactHits]
        Map<String, String> names = new HashMap<>();

        for (Prediction p : all) {
            names.put(p.getUserId(), p.getUsername());
            int[] s = stats.computeIfAbsent(p.getUserId(), k -> new int[3]);
            if (p.isSettled()) {
                s[0] += p.getPointsAwarded();
                s[1] += 1;
                if (p.getActualBucket() != null && p.getActualBucket().equals(p.getBucket())) {
                    s[2] += 1;
                }
            }
        }

        List<LeaderboardEntry> entries = new ArrayList<>();
        for (Map.Entry<String, int[]> e : stats.entrySet()) {
            int[] s = e.getValue();
            entries.add(new LeaderboardEntry(0, e.getKey(), names.get(e.getKey()), s[0], s[1], s[2]));
        }

        entries.sort(Comparator.comparingInt(LeaderboardEntry::totalPoints).reversed()
                .thenComparing(Comparator.comparingInt(LeaderboardEntry::exactHits).reversed())
                .thenComparing(LeaderboardEntry::username));

        List<LeaderboardEntry> ranked = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry e = entries.get(i);
            ranked.add(new LeaderboardEntry(i + 1, e.userId(), e.username(), e.totalPoints(), e.settledCount(), e.exactHits()));
        }
        return ranked;
    }
}
