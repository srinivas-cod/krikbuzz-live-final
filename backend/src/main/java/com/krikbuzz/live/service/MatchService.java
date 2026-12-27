package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.MatchDtos.*;
import com.krikbuzz.live.model.*;
import com.krikbuzz.live.repository.DeliveryRepository;
import com.krikbuzz.live.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class MatchService {
    private final MatchRepository matchRepository;
    private final DeliveryRepository deliveryRepository;
    private final CommentaryService commentaryService;
    private final PredictionService predictionService;
    private final MatchBroadcaster broadcaster;

    public MatchService(
            MatchRepository matchRepository,
            DeliveryRepository deliveryRepository,
            CommentaryService commentaryService,
            PredictionService predictionService,
            MatchBroadcaster broadcaster
    ) {
        this.matchRepository = matchRepository;
        this.deliveryRepository = deliveryRepository;
        this.commentaryService = commentaryService;
        this.predictionService = predictionService;
        this.broadcaster = broadcaster;
    }

    public synchronized MatchSummaryResponse createMatch(CreateMatchRequest req) {
        Match match = new Match();
        match.setId(UUID.randomUUID().toString());
        match.setTitle(req.title().trim());
        match.setTeamA(req.teamA().trim());
        match.setTeamB(req.teamB().trim());
        match.setVenue(req.venue().trim());
        match.setTotalOvers(req.totalOvers());
        match.setStatus(MatchStatus.LIVE);
        match.setCurrentInnings(1);
        match.setBattingTeam(req.teamA().trim());
        match.setBowlingTeam(req.teamB().trim());
        match.setStriker(req.striker().trim());
        match.setNonStriker(req.nonStriker().trim());
        match.setCurrentBowler(req.openingBowler().trim());
        match.setLastSequence(0);
        match.setCreatedAt(Instant.now());
        match.setUpdatedAt(Instant.now());

        matchRepository.save(match);
        return toSummary(match);
    }

    public List<MatchSummaryResponse> listMatches() {
        return matchRepository.findAll().stream().map(this::toSummary).toList();
    }

    public MatchSummaryResponse getMatch(String matchId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NoSuchElementException("Match not found: " + matchId));
        return toSummary(match);
    }

    public List<Delivery> getDeliveries(String matchId, long afterSeq) {
        if (!matchRepository.findById(matchId).isPresent()) {
            throw new NoSuchElementException("Match not found: " + matchId);
        }
        return afterSeq > 0
                ? deliveryRepository.findByMatchIdAndSequenceGreaterThan(matchId, afterSeq)
                : deliveryRepository.findByMatchId(matchId);
    }

    public synchronized MatchSummaryResponse updateStatus(String matchId, UpdateMatchStatusRequest req) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NoSuchElementException("Match not found: " + matchId));
        match.setStatus(req.status());
        if (req.resultSummary() != null) {
            match.setResultSummary(req.resultSummary());
        }
        match.setUpdatedAt(Instant.now());
        matchRepository.save(match);

        MatchSummaryResponse summary = toSummary(match);
        broadcaster.broadcastMatchUpdate(matchId, summary);
        return summary;
    }

    public synchronized MatchSummaryResponse startSecondInnings(String matchId, StartSecondInningsRequest req) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NoSuchElementException("Match not found: " + matchId));
        if (match.getCurrentInnings() == 2) {
            throw new IllegalStateException("Second innings has already started");
        }
        match.setCurrentInnings(2);
        match.setBattingTeam(match.getTeamB());
        match.setBowlingTeam(match.getTeamA());
        match.setStriker(req.striker().trim());
        match.setNonStriker(req.nonStriker().trim());
        match.setCurrentBowler(req.openingBowler().trim());
        match.setStatus(MatchStatus.LIVE);
        match.setUpdatedAt(Instant.now());
        matchRepository.save(match);

        MatchSummaryResponse summary = toSummary(match);
        broadcaster.broadcastMatchUpdate(matchId, summary);
        return summary;
    }

    public synchronized Delivery recordDelivery(String matchId, RecordDeliveryRequest req) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NoSuchElementException("Match not found: " + matchId));

        if (match.getStatus() != MatchStatus.LIVE) {
            throw new IllegalStateException("Match is not LIVE (current status: " + match.getStatus() + ")");
        }

        int innings = match.getCurrentInnings();
        int legalBallsBefore = match.getCurrentLegalBalls();
        int overNumber = (legalBallsBefore / 6) + 1;

        if (overNumber > match.getTotalOvers()) {
            throw new IllegalStateException("Innings overs limit (" + match.getTotalOvers() + ") already reached");
        }

        ExtraType extraType = req.extraType() == null ? ExtraType.NONE : req.extraType();
        boolean legalDelivery = (extraType != ExtraType.WIDE && extraType != ExtraType.NO_BALL);

        int computedExtraRuns = req.extraRuns();
        if ((extraType == ExtraType.WIDE || extraType == ExtraType.NO_BALL) && computedExtraRuns == 0) {
            computedExtraRuns = 1;
        }
        int runsOffBat = (extraType == ExtraType.WIDE || extraType == ExtraType.BYE || extraType == ExtraType.LEG_BYE)
                ? 0
                : req.runsOffBat();
        int totalRuns = runsOffBat + computedExtraRuns;

        int newLegalBalls = legalDelivery ? legalBallsBefore + 1 : legalBallsBefore;
        int ballInOver = legalDelivery ? ((newLegalBalls - 1) % 6) + 1 : (legalBallsBefore % 6);
        String overLabel;
        if (legalDelivery) {
            overLabel = (overNumber - 1) + "." + ballInOver;
        } else {
            String suffix = extraType == ExtraType.WIDE ? "wd" : "nb";
            overLabel = (overNumber - 1) + "." + ballInOver + suffix;
        }

        long nextSeq = match.getLastSequence() + 1;
        match.setLastSequence(nextSeq);

        // Update innings score
        if (innings == 1) {
            match.setInnings1Runs(match.getInnings1Runs() + totalRuns);
            match.setInnings1LegalBalls(newLegalBalls);
            if (req.wicket()) {
                match.setInnings1Wickets(match.getInnings1Wickets() + 1);
            }
        } else {
            match.setInnings2Runs(match.getInnings2Runs() + totalRuns);
            match.setInnings2LegalBalls(newLegalBalls);
            if (req.wicket()) {
                match.setInnings2Wickets(match.getInnings2Wickets() + 1);
            }
        }

        String batsman = (req.batsman() != null && !req.batsman().isBlank()) ? req.batsman().trim() : match.getStriker();
        String bowler = (req.bowler() != null && !req.bowler().isBlank()) ? req.bowler().trim() : match.getCurrentBowler();

        Delivery delivery = new Delivery();
        delivery.setId(UUID.randomUUID().toString());
        delivery.setMatchId(matchId);
        delivery.setSequence(nextSeq);
        delivery.setInnings(innings);
        delivery.setOverNumber(overNumber);
        delivery.setBallInOver(ballInOver);
        delivery.setOverBallLabel(overLabel);
        delivery.setBatsman(batsman);
        delivery.setBowler(bowler);
        delivery.setRunsOffBat(runsOffBat);
        delivery.setExtraType(extraType);
        delivery.setExtraRuns(computedExtraRuns);
        delivery.setTotalRuns(totalRuns);
        delivery.setLegalDelivery(legalDelivery);
        delivery.setWicket(req.wicket());
        delivery.setWicketType(req.wicket() ? req.wicketType() : null);
        delivery.setDismissedPlayer(req.wicket()
                ? (req.dismissedPlayer() != null && !req.dismissedPlayer().isBlank() ? req.dismissedPlayer().trim() : batsman)
                : null);
        delivery.setTimestamp(Instant.now());

        // Generate honest deterministic commentary
        CommentaryService.CommentaryResult comm = commentaryService.generateCommentary(match, delivery);
        delivery.setCommentary(comm.text());
        delivery.setCommentarySource(comm.source());

        deliveryRepository.save(delivery);

        // Rotate strike on odd runs off bat / byes / leg-byes
        if (runsOffBat % 2 == 1 || ((extraType == ExtraType.BYE || extraType == ExtraType.LEG_BYE) && computedExtraRuns % 2 == 1)) {
            swapStrike(match);
        }

        if (req.wicket() && req.nextBatsman() != null && !req.nextBatsman().isBlank()) {
            match.setStriker(req.nextBatsman().trim());
        }

        boolean overCompleted = legalDelivery && (newLegalBalls % 6 == 0);
        if (overCompleted) {
            swapStrike(match);
            if (req.nextBowler() != null && !req.nextBowler().isBlank()) {
                match.setCurrentBowler(req.nextBowler().trim());
            }
        }

        // Check innings/match end conditions
        if (innings == 1 && (newLegalBalls >= match.getTotalOvers() * 6 || match.getInnings1Wickets() >= 10)) {
            match.setStatus(MatchStatus.INNINGS_BREAK);
        } else if (innings == 2) {
            if (match.getInnings2Runs() >= match.getInnings1Runs() + 1) {
                match.setStatus(MatchStatus.COMPLETED);
                int wicketsLeft = 10 - match.getInnings2Wickets();
                match.setResultSummary(match.getTeamB() + " won by " + wicketsLeft + " wicket(s)");
            } else if (newLegalBalls >= match.getTotalOvers() * 6 || match.getInnings2Wickets() >= 10) {
                match.setStatus(MatchStatus.COMPLETED);
                if (match.getInnings2Runs() == match.getInnings1Runs()) {
                    match.setResultSummary("Match Tied!");
                } else {
                    int margin = match.getInnings1Runs() - match.getInnings2Runs();
                    match.setResultSummary(match.getTeamA() + " won by " + margin + " run(s)");
                }
            }
        }

        match.setUpdatedAt(Instant.now());
        matchRepository.save(match);

        // Settle predictions if the over completed
        if (overCompleted) {
            predictionService.settleOver(matchId, innings, overNumber);
        }

        MatchSummaryResponse summary = toSummary(match);
        broadcaster.broadcastDelivery(matchId, delivery, summary);
        return delivery;
    }

    private void swapStrike(Match match) {
        String temp = match.getStriker();
        match.setStriker(match.getNonStriker());
        match.setNonStriker(temp);
    }

    public MatchSummaryResponse toSummary(Match m) {
        return new MatchSummaryResponse(
                m.getId(),
                m.getTitle(),
                m.getTeamA(),
                m.getTeamB(),
                m.getVenue(),
                m.getTotalOvers(),
                m.getStatus(),
                m.getCurrentInnings(),
                m.getBattingTeam(),
                m.getBowlingTeam(),
                m.getInnings1Runs(),
                m.getInnings1Wickets(),
                m.formatOvers(m.getInnings1LegalBalls()),
                m.getInnings2Runs(),
                m.getInnings2Wickets(),
                m.formatOvers(m.getInnings2LegalBalls()),
                m.getCurrentRuns(),
                m.getCurrentWickets(),
                m.getCurrentOversFormatted(),
                m.getCurrentOverNumber(),
                m.getCurrentRunRate(),
                m.getTarget(),
                m.getStriker(),
                m.getNonStriker(),
                m.getCurrentBowler(),
                m.getLastSequence(),
                m.getResultSummary()
        );
    }
}
