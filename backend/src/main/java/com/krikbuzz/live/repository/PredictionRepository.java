package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.Prediction;
import java.util.List;
import java.util.Optional;

public interface PredictionRepository {
    Prediction save(Prediction prediction);
    List<Prediction> findByMatchId(String matchId);
    List<Prediction> findByMatchIdAndInningsAndOverNumber(String matchId, int innings, int overNumber);
    Optional<Prediction> findByMatchIdAndInningsAndOverNumberAndUserId(String matchId, int innings, int overNumber, String userId);
}
