package com.krikbuzz.live.service;

import com.krikbuzz.live.model.ModerationStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class ModerationService {
    private static final List<String> BLOCKED_TERMS = List.of(
            "scam", "fix this match", "match fixing", "hate you", "kill", "idiot", "stupid", "moron", "abuse"
    );

    private static final List<String> FLAGGED_TERMS = List.of(
            "spam", "http://", "https://", "free money", "bet now", "telegram"
    );

    public record ModerationResult(ModerationStatus status, String reason) {}

    /**
     * Deterministic AI-moderation rule engine with honest reasons.
     */
    public ModerationResult moderate(String text) {
        if (text == null || text.isBlank()) {
            return new ModerationResult(ModerationStatus.BLOCKED, "Empty message");
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String term : BLOCKED_TERMS) {
            if (lower.contains(term)) {
                return new ModerationResult(ModerationStatus.BLOCKED, "Blocked by moderation: abusive or prohibited term");
            }
        }
        for (String term : FLAGGED_TERMS) {
            if (lower.contains(term)) {
                return new ModerationResult(ModerationStatus.FLAGGED, "Flagged by moderation: promotional or link content");
            }
        }
        return new ModerationResult(ModerationStatus.APPROVED, null);
    }
}
