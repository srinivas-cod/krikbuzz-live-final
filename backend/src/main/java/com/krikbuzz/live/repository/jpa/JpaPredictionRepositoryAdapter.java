package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.Prediction;
import com.krikbuzz.live.repository.PredictionRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaPredictionRepositoryAdapter implements PredictionRepository {
    private final SpringDataPredictionRepository jpa;

    public JpaPredictionRepositoryAdapter(SpringDataPredictionRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Prediction save(Prediction prediction) {
        return jpa.save(prediction);
    }

    @Override
    public List<Prediction> findByMatchId(String matchId) {
        return jpa.findByMatchId(matchId);
    }

    @Override
    public List<Prediction> findByMatchIdAndInningsAndOverNumber(String matchId, int innings, int overNumber) {
        return jpa.findByMatchIdAndInningsAndOverNumber(matchId, innings, overNumber);
    }

    @Override
    public Optional<Prediction> findByMatchIdAndInningsAndOverNumberAndUserId(String matchId, int innings, int overNumber, String userId) {
        return jpa.findByMatchIdAndInningsAndOverNumberAndUserId(matchId, innings, overNumber, userId);
    }
}
