package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.Delivery;
import java.util.List;

public interface DeliveryRepository {
    Delivery save(Delivery delivery);
    List<Delivery> findByMatchId(String matchId);
    List<Delivery> findByMatchIdAndSequenceGreaterThan(String matchId, long afterSequence);
    List<Delivery> findByMatchIdAndInningsAndOverNumber(String matchId, int innings, int overNumber);
}
