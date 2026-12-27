package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataDeliveryRepository extends JpaRepository<Delivery, String> {
    List<Delivery> findByMatchIdOrderBySequenceAsc(String matchId);
    List<Delivery> findByMatchIdAndSequenceGreaterThanOrderBySequenceAsc(String matchId, long afterSequence);
    List<Delivery> findByMatchIdAndInningsAndOverNumberOrderBySequenceAsc(String matchId, int innings, int overNumber);
}
