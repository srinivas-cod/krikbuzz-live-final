package com.krikbuzz.live.repository.jpa;

import com.krikbuzz.live.model.ChatMessage;
import com.krikbuzz.live.repository.ChatRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Primary
public class JpaChatRepositoryAdapter implements ChatRepository {
    private final SpringDataChatRepository jpa;

    public JpaChatRepositoryAdapter(SpringDataChatRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public ChatMessage save(ChatMessage message) {
        return jpa.save(message);
    }

    @Override
    public List<ChatMessage> findByMatchId(String matchId) {
        return jpa.findByMatchIdOrderByTimestampAsc(matchId);
    }
}
