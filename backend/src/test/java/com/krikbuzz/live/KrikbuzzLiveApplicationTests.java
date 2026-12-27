package com.krikbuzz.live;

import com.krikbuzz.live.dto.AuthDtos.LoginRequest;
import com.krikbuzz.live.dto.AuthDtos.SignupRequest;
import com.krikbuzz.live.dto.ChatDtos.SendChatRequest;
import com.krikbuzz.live.dto.MatchDtos.CreateMatchRequest;
import com.krikbuzz.live.dto.MatchDtos.RecordDeliveryRequest;
import com.krikbuzz.live.dto.PredictionDtos.SubmitPredictionRequest;
import com.krikbuzz.live.model.ExtraType;
import com.krikbuzz.live.model.ModerationStatus;
import com.krikbuzz.live.model.Role;
import com.krikbuzz.live.security.JwtService;
import com.krikbuzz.live.security.UserPrincipal;
import com.krikbuzz.live.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class KrikbuzzLiveApplicationTests {

    @Autowired private AuthService authService;
    @Autowired private JwtService jwtService;
    @Autowired private MatchService matchService;
    @Autowired private PredictionService predictionService;
    @Autowired private ChatService chatService;
    @Autowired private AskMatchService askMatchService;

    @Test
    void contextLoadsAndSeedsMatch() {
        var matches = matchService.listMatches();
        assertFalse(matches.isEmpty(), "Seeded match should exist");
    }

    @Test
    void authSignupLoginAndJwtValidation() {
        var email = "testfan_" + System.nanoTime() + "@krikbuzz.live";
        var signup = authService.signup(new SignupRequest(email, "password123", "TestFan"));
        assertNotNull(signup.token());
        assertNotNull(signup.user());
        assertEquals("FAN", signup.user().role());
        assertEquals("TestFan", signup.user().name());
        assertTrue(jwtService.isValid(signup.token()));

        var login = authService.login(new LoginRequest(email, "password123"));
        assertEquals(signup.user().id(), login.user().id());
    }

    @Test
    void scoringReplayPredictionsAndAskMatch() {
        var match = matchService.createMatch(new CreateMatchRequest(
                "Test Match", "IND", "ENG", "Test Ground", 2, "A", "B", "Bowler1"
        ));
        var fanExact = new UserPrincipal("u-exact-" + System.nanoTime(), "ExactFan", "e@test.com", "hash", Role.FAN);
        var fanAdj = new UserPrincipal("u-adj-" + System.nanoTime(), "AdjFan", "a@test.com", "hash", Role.FAN);

        // Predict over 1 before it starts: exact = 11+, adjacent = 6-10
        var pred = predictionService.submitPrediction(match.id(), new SubmitPredictionRequest(1, 1, "11+"), fanExact);
        assertEquals("11+", pred.getBucket());
        predictionService.submitPrediction(match.id(), new SubmitPredictionRequest(1, 1, "6-10"), fanAdj);

        // Duplicate prediction by same fan for same innings/over must fail
        assertThrows(IllegalStateException.class, () ->
                predictionService.submitPrediction(match.id(), new SubmitPredictionRequest(1, 1, "0-5"), fanExact));

        // Ball 1: 4 runs
        var d1 = matchService.recordDelivery(match.id(),
                new RecordDeliveryRequest(4, ExtraType.NONE, 0, false, null, null, null, null, "A", "Bowler1"));
        assertEquals(1L, d1.getSequence());
        assertEquals("DETERMINISTIC_FALLBACK", d1.getCommentarySource());

        // Over 1 has started — new prediction must lock
        var lateFan = new UserPrincipal("u-late-" + System.nanoTime(), "LateFan", "l@test.com", "hash", Role.FAN);
        assertThrows(IllegalStateException.class, () ->
                predictionService.submitPrediction(match.id(), new SubmitPredictionRequest(1, 1, "11+"), lateFan));

        // Wide ball: extra delivery, sequence increments, legal balls stay 1
        var dWide = matchService.recordDelivery(match.id(),
                new RecordDeliveryRequest(0, ExtraType.WIDE, 1, false, null, null, null, null, "A", "Bowler1"));
        assertFalse(dWide.isLegalDelivery());
        assertEquals(2L, dWide.getSequence());

        // Replay after sequence 1 returns only dWide
        var replay = matchService.getDeliveries(match.id(), 1L);
        assertEquals(1, replay.size());
        assertEquals(2L, replay.get(0).getSequence());

        // Finish over 1 (total 4+1+2+1+0+2+2 = 12 runs => bucket "11+")
        matchService.recordDelivery(match.id(), new RecordDeliveryRequest(2, ExtraType.NONE, 0, false, null, null, null, null, "A", "Bowler1"));
        matchService.recordDelivery(match.id(), new RecordDeliveryRequest(1, ExtraType.NONE, 0, false, null, null, null, null, "A", "Bowler1"));
        matchService.recordDelivery(match.id(), new RecordDeliveryRequest(0, ExtraType.NONE, 0, false, null, null, null, null, "B", "Bowler1"));
        matchService.recordDelivery(match.id(), new RecordDeliveryRequest(2, ExtraType.NONE, 0, false, null, null, null, null, "B", "Bowler1"));
        matchService.recordDelivery(match.id(), new RecordDeliveryRequest(2, ExtraType.NONE, 0, false, null, null, null, null, "B", "Bowler1"));

        var updated = matchService.getMatch(match.id());
        assertEquals(12, updated.currentRuns());
        assertEquals("1.0", updated.currentOvers());

        // Leaderboard: exact bucket (11+) gets 10 pts, adjacent bucket (6-10) gets 3 pts
        var lb = predictionService.getLeaderboard(match.id());
        assertEquals(2, lb.size());
        assertEquals(10, lb.get(0).totalPoints());
        assertEquals(1, lb.get(0).exactHits());
        assertEquals(3, lb.get(1).totalPoints());
        assertEquals(0, lb.get(1).exactHits());

        // Ask the Match grounded answer + unsupported refusal
        var ask = askMatchService.ask(match.id(), "What is the score?");
        assertTrue(ask.answer().contains("12/0"));
        assertEquals("GROUNDED_DETERMINISTIC_ENGINE", ask.source());

        var refuse = askMatchService.ask(match.id(), "What will the weather be tomorrow?");
        assertTrue(refuse.answer().toLowerCase().contains("cannot answer"));
    }

    @Test
    void chatModerationAndRateLimit() {
        var match = matchService.listMatches().get(0);
        var user = new UserPrincipal("u-chat-" + System.nanoTime(), "Chatter", "c@test.com", "hash", Role.FAN);

        var ok = chatService.postMessage(match.id(), new SendChatRequest("Great shot!"), user);
        assertEquals(ModerationStatus.APPROVED, ok.getModerationStatus());

        var flagged = chatService.postMessage(match.id(), new SendChatRequest("Check https://spam.example"), user);
        assertEquals(ModerationStatus.FLAGGED, flagged.getModerationStatus());

        var blocked = chatService.postMessage(match.id(), new SendChatRequest("This is a scam"), user);
        assertEquals(ModerationStatus.BLOCKED, blocked.getModerationStatus());
        assertTrue(blocked.getText().contains("removed"));

        // 2 more allowed (total 5), 6th must be rate limited
        chatService.postMessage(match.id(), new SendChatRequest("msg 4"), user);
        chatService.postMessage(match.id(), new SendChatRequest("msg 5"), user);
        assertThrows(IllegalStateException.class, () ->
                chatService.postMessage(match.id(), new SendChatRequest("msg 6"), user));
    }
}
