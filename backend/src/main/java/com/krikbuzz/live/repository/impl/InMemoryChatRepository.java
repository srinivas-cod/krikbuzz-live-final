package com.krikbuzz.live.repository.impl;

import com.krikbuzz.live.model.ChatMessage;
import com.krikbuzz.live.repository.ChatRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class InMemoryChatRepository implements ChatRepository {
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<ChatMessage>> byMatch = new ConcurrentHashMap<>();

    @Override
    public ChatMessage save(ChatMessage message) {
        byMatch.computeIfAbsent(message.getMatchId(), k -> new CopyOnWriteArrayList<>()).add(message);
        return message;
    }

    @Override
    public List<ChatMessage> findByMatchId(String matchId) {
        List<ChatMessage> list = new ArrayList<>(byMatch.getOrDefault(matchId, new CopyOnWriteArrayList<>()));
        list.sort(Comparator.comparing(ChatMessage::getTimestamp));
        return list;
    }
}
