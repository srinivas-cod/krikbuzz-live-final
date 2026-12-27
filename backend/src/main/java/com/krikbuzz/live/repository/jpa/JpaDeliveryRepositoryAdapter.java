package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.Delivery;
import com.krikbuzz.live.repository.DeliveryRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Primary
public class JpaDeliveryRepositoryAdapter implements DeliveryRepository {
    private final SpringDataDeliveryRepository jpa;

    public JpaDeliveryRepositoryAdapter(SpringDataDeliveryRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Delivery save(Delivery delivery) {
        return jpa.save(delivery);
    }

    @Override
    public List<Delivery> findByMatchId(String matchId) {
        return jpa.findByMatchIdOrderBySequenceAsc(matchId);
    }

    @Override
    public List<Delivery> findByMatchIdAndSequenceGreaterThan(String matchId, long afterSequence) {
        return jpa.findByMatchIdAndSequenceGreaterThanOrderBySequenceAsc(matchId, afterSequence);
    }

    @Override
    public List<Delivery> findByMatchIdAndInningsAndOverNumber(String matchId, int innings, int overNumber) {
        return jpa.findByMatchIdAndInningsAndOverNumberOrderBySequenceAsc(matchId, innings, overNumber);
    }
}
