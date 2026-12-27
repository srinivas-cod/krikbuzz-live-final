package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataPredictionRepository extends JpaRepository<Prediction, String> {
    List<Prediction> findByMatchId(String matchId);
    List<Prediction> findByMatchIdAndInningsAndOverNumber(String matchId, int innings, int overNumber);
    Optional<Prediction> findByMatchIdAndInningsAndOverNumberAndUserId(String matchId, int innings, int overNumber, String userId);
}
