package com.krikbuzz.live.repository.impl;

import com.krikbuzz.live.model.Prediction;
import com.krikbuzz.live.repository.PredictionRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryPredictionRepository implements PredictionRepository {
    private final ConcurrentHashMap<String, Prediction> predictions = new ConcurrentHashMap<>();

    @Override
    public Prediction save(Prediction prediction) {
        predictions.put(prediction.getId(), prediction);
        return prediction;
    }

    @Override
    public List<Prediction> findByMatchId(String matchId) {
        List<Prediction> result = new ArrayList<>();
        for (Prediction p : predictions.values()) {
            if (p.getMatchId().equals(matchId)) {
                result.add(p);
            }
        }
        return result;
    }

    @Override
    public List<Prediction> findByMatchIdAndInningsAndOverNumber(String matchId, int innings, int overNumber) {
        return findByMatchId(matchId).stream()
                .filter(p -> p.getInnings() == innings && p.getOverNumber() == overNumber)
                .toList();
    }

    @Override
    public Optional<Prediction> findByMatchIdAndInningsAndOverNumberAndUserId(String matchId, int innings, int overNumber, String userId) {
        return findByMatchIdAndInningsAndOverNumber(matchId, innings, overNumber).stream()
                .filter(p -> p.getUserId().equals(userId))
                .findFirst();
    }
}
