package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.ChatDtos.SendChatRequest;
import com.krikbuzz.live.model.ChatMessage;
import com.krikbuzz.live.security.UserPrincipal;
import com.krikbuzz.live.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public List<ChatMessage> getMessages(@PathVariable String matchId) {
        return chatService.getMessages(matchId);
    }

    @PostMapping
    public ResponseEntity<ChatMessage> sendMessage(
            @PathVariable String matchId,
            @Valid @RequestBody SendChatRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        ChatMessage msg = chatService.postMessage(matchId, request, principal);
        if (msg.getModerationStatus() == com.krikbuzz.live.model.ModerationStatus.BLOCKED) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(msg);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(msg);
    }
}
