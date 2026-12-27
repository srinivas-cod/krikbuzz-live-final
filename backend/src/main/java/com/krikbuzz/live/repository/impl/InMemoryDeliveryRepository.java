package com.krikbuzz.live.repository.impl;

import com.krikbuzz.live.model.Delivery;
import com.krikbuzz.live.repository.DeliveryRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class InMemoryDeliveryRepository implements DeliveryRepository {
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Delivery>> byMatch = new ConcurrentHashMap<>();

    @Override
    public Delivery save(Delivery delivery) {
        byMatch.computeIfAbsent(delivery.getMatchId(), k -> new CopyOnWriteArrayList<>()).add(delivery);
        return delivery;
    }

    @Override
    public List<Delivery> findByMatchId(String matchId) {
        List<Delivery> list = new ArrayList<>(byMatch.getOrDefault(matchId, new CopyOnWriteArrayList<>()));
        list.sort(Comparator.comparingLong(Delivery::getSequence));
        return list;
    }

    @Override
    public List<Delivery> findByMatchIdAndSequenceGreaterThan(String matchId, long afterSequence) {
        return findByMatchId(matchId).stream()
                .filter(d -> d.getSequence() > afterSequence)
                .toList();
    }

    @Override
    public List<Delivery> findByMatchIdAndInningsAndOverNumber(String matchId, int innings, int overNumber) {
        return findByMatchId(matchId).stream()
                .filter(d -> d.getInnings() == innings && d.getOverNumber() == overNumber)
                .toList();
    }
}
