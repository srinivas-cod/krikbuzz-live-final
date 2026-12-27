package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.MatchDtos.MatchSummaryResponse;
import com.krikbuzz.live.dto.PredictionDtos.LeaderboardEntry;
import com.krikbuzz.live.model.ChatMessage;
import com.krikbuzz.live.model.Delivery;
import com.krikbuzz.live.ws.MatchWebSocketHandler;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MatchBroadcaster {
    private final MatchWebSocketHandler wsHandler;

    public MatchBroadcaster(MatchWebSocketHandler wsHandler) {
        this.wsHandler = wsHandler;
    }

    public void broadcastDelivery(String matchId, Delivery delivery, MatchSummaryResponse summary) {
        wsHandler.broadcast(matchId, Map.of(
                "type", "ball",
                "replay", false,
                "seq", delivery.getSequence(),
                "sequence", delivery.getSequence(),
                "data", delivery,
                "match", summary
        ));
    }

    public void broadcastMatchUpdate(String matchId, MatchSummaryResponse summary) {
        wsHandler.broadcast(matchId, Map.of(
                "type", "MATCH_UPDATE",
                "match", summary
        ));
    }

    public void broadcastChat(String matchId, ChatMessage message) {
        wsHandler.broadcast(matchId, Map.of(
                "type", "CHAT",
                "data", message
        ));
    }

    public void broadcastLeaderboard(String matchId, List<LeaderboardEntry> leaderboard) {
        wsHandler.broadcast(matchId, Map.of(
                "type", "LEADERBOARD",
                "data", leaderboard
        ));
    }
}
