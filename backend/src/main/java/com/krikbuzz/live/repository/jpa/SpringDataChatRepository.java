package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataChatRepository extends JpaRepository<ChatMessage, String> {
    List<ChatMessage> findByMatchIdOrderByTimestampAsc(String matchId);
}
