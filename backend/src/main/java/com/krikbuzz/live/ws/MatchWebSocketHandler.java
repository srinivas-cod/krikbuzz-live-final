package com.krikbuzz.live.ws;

import tools.jackson.databind.ObjectMapper;
import com.krikbuzz.live.model.Delivery;
import com.krikbuzz.live.repository.DeliveryRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class MatchWebSocketHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper;
    private final DeliveryRepository deliveryRepository;
    private final ConcurrentHashMap<String, Set<WebSocketSession>> matchSessions = new ConcurrentHashMap<>();

    public MatchWebSocketHandler(ObjectMapper objectMapper, DeliveryRepository deliveryRepository) {
        this.objectMapper = objectMapper;
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        URI uri = session.getUri();
        String matchId = extractQueryParam(uri, "matchId");
        String afterSeqStr = extractQueryParam(uri, "since");
        if (afterSeqStr == null || afterSeqStr.isBlank()) {
            afterSeqStr = extractQueryParam(uri, "afterSeq");
        }
        if (matchId == null || matchId.isBlank()) {
            session.close(CloseStatus.BAD_DATA.withReason("matchId query param is required"));
            return;
        }
        session.getAttributes().put("matchId", matchId);
        matchSessions.computeIfAbsent(matchId, k -> new CopyOnWriteArraySet<>()).add(session);

        long afterSeq = 0;
        if (afterSeqStr != null && !afterSeqStr.isBlank()) {
            try {
                afterSeq = Long.parseLong(afterSeqStr);
            } catch (NumberFormatException ignored) {
                afterSeq = 0;
            }
        }

        // Send missed-delivery replay immediately on connect/reconnect
        if (afterSeq > 0) {
            List<Delivery> missed = deliveryRepository.findByMatchIdAndSequenceGreaterThan(matchId, afterSeq);
            sendToSession(session, Map.of(
                    "type", "REPLAY_START",
                    "since", afterSeq,
                    "afterSeq", afterSeq,
                    "count", missed.size()
            ));
            for (Delivery d : missed) {
                sendToSession(session, Map.of(
                        "type", "ball",
                        "replay", true,
                        "seq", d.getSequence(),
                        "sequence", d.getSequence(),
                        "data", d
                ));
            }
            sendToSession(session, Map.of(
                    "type", "REPLAY_COMPLETE",
                    "count", missed.size()
            ));
        } else {
            sendToSession(session, Map.of(
                    "type", "CONNECTED",
                    "matchId", matchId
            ));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object matchIdObj = session.getAttributes().get("matchId");
        if (matchIdObj instanceof String matchId) {
            Set<WebSocketSession> sessions = matchSessions.get(matchId);
            if (sessions != null) {
                sessions.remove(session);
            }
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Clients can send {"type":"PING"} for keepalive
        if (message.getPayload().contains("PING")) {
            sendToSession(session, Map.of("type", "PONG"));
        }
    }

    public void broadcast(String matchId, Object payload) {
        Set<WebSocketSession> sessions = matchSessions.get(matchId);
        if (sessions == null || sessions.isEmpty()) return;
        for (WebSocketSession s : sessions) {
            if (s.isOpen()) {
                sendToSession(s, payload);
            }
        }
    }

    private void sendToSession(WebSocketSession session, Object payload) {
        try {
            synchronized (session) {
                String json = objectMapper.writeValueAsString(payload);
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException ignored) {
            // Session likely closed mid-send
        }
    }

    private String extractQueryParam(URI uri, String key) {
        if (uri == null) return null;
        return UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst(key);
    }
}
