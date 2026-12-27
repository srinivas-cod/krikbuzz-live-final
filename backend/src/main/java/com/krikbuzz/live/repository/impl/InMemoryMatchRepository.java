package com.krikbuzz.live.repository.impl;

import com.krikbuzz.live.model.Match;
import com.krikbuzz.live.repository.MatchRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryMatchRepository implements MatchRepository {
    private final ConcurrentHashMap<String, Match> matches = new ConcurrentHashMap<>();

    @Override
    public Match save(Match match) {
        matches.put(match.getId(), match);
        return match;
    }

    @Override
    public Optional<Match> findById(String id) {
        return Optional.ofNullable(matches.get(id));
    }

    @Override
    public List<Match> findAll() {
        List<Match> list = new ArrayList<>(matches.values());
        list.sort(Comparator.comparing(Match::getCreatedAt).reversed());
        return list;
    }
}
