package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.Match;
import com.krikbuzz.live.repository.MatchRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaMatchRepositoryAdapter implements MatchRepository {
    private final SpringDataMatchRepository jpa;

    public JpaMatchRepositoryAdapter(SpringDataMatchRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Match save(Match match) {
        return jpa.save(match);
    }

    @Override
    public Optional<Match> findById(String id) {
        return jpa.findById(id);
    }

    @Override
    public List<Match> findAll() {
        return jpa.findAllByOrderByCreatedAtDesc();
    }
}
