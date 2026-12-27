package com.krikbuzz.live.repository;

import com.krikbuzz.live.model.ChatMessage;
import java.util.List;

public interface ChatRepository {
    ChatMessage save(ChatMessage message);
    List<ChatMessage> findByMatchId(String matchId);
}
