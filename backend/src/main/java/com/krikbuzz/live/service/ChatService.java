package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.ChatDtos.SendChatRequest;
import com.krikbuzz.live.model.ChatMessage;
import com.krikbuzz.live.model.ModerationStatus;
import com.krikbuzz.live.repository.ChatRepository;
import com.krikbuzz.live.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ChatService {
    private final ChatRepository chatRepository;
    private final RateLimiterService rateLimiterService;
    private final ModerationService moderationService;
    private final MatchBroadcaster broadcaster;

    public ChatService(
            ChatRepository chatRepository,
            RateLimiterService rateLimiterService,
            ModerationService moderationService,
            MatchBroadcaster broadcaster
    ) {
        this.chatRepository = chatRepository;
        this.rateLimiterService = rateLimiterService;
        this.moderationService = moderationService;
        this.broadcaster = broadcaster;
    }

    public ChatMessage postMessage(String matchId, SendChatRequest request, UserPrincipal user) {
        if (!rateLimiterService.allow(user.getId())) {
            throw new IllegalStateException("Rate limit exceeded: max 5 messages per 10 seconds");
        }
        ModerationService.ModerationResult mod = moderationService.moderate(request.text());
        ChatMessage msg = new ChatMessage();
        msg.setId(UUID.randomUUID().toString());
        msg.setMatchId(matchId);
        msg.setUserId(user.getId());
        msg.setUsername(user.getDisplayName());
        msg.setRole(user.getRole().name());
        msg.setText(mod.status() == ModerationStatus.BLOCKED ? "[Message removed by AI moderation]" : request.text().trim());
        msg.setModerationStatus(mod.status());
        msg.setModerationReason(mod.reason());
        msg.setTimestamp(Instant.now());

        chatRepository.save(msg);
        broadcaster.broadcastChat(matchId, msg);
        return msg;
    }

    public List<ChatMessage> getMessages(String matchId) {
        return chatRepository.findByMatchId(matchId);
    }
}
