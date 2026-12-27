package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.Match;
import java.util.List;
import java.util.Optional;

public interface MatchRepository {
    Match save(Match match);
    Optional<Match> findById(String id);
    List<Match> findAll();
}
