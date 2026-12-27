package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataMatchRepository extends JpaRepository<Match, String> {
    List<Match> findAllByOrderByCreatedAtDesc();
}
