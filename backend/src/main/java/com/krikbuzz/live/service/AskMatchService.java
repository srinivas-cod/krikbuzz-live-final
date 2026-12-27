package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.AiDtos.AskMatchResponse;
import com.krikbuzz.live.model.Delivery;
import com.krikbuzz.live.model.Match;
import com.krikbuzz.live.repository.DeliveryRepository;
import com.krikbuzz.live.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AskMatchService {
    private final MatchRepository matchRepository;
    private final DeliveryRepository deliveryRepository;

    public AskMatchService(MatchRepository matchRepository, DeliveryRepository deliveryRepository) {
        this.matchRepository = matchRepository;
        this.deliveryRepository = deliveryRepository;
    }

    public AskMatchResponse ask(String matchId, String question) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NoSuchElementException("Match not found: " + matchId));
        List<Delivery> deliveries = deliveryRepository.findByMatchId(matchId);

        String q = question.toLowerCase(Locale.ROOT);
        long fours = deliveries.stream().filter(d -> d.getRunsOffBat() == 4).count();
        long sixes = deliveries.stream().filter(d -> d.getRunsOffBat() == 6).count();
        long wickets = deliveries.stream().filter(Delivery::isWicket).count();
        int extras = deliveries.stream().mapToInt(Delivery::getExtraRuns).sum();

        List<String> facts = new ArrayList<>();
        facts.add(String.format("Score: %s %d/%d (%s overs, CRR %.2f)",
                match.getBattingTeam(), match.getCurrentRuns(), match.getCurrentWickets(),
                match.getCurrentOversFormatted(), match.getCurrentRunRate()));
        facts.add(String.format("Deliveries recorded: %d | Boundaries: %d fours, %d sixes | Extras: %d",
                deliveries.size(), fours, sixes, extras));
        if (match.getTarget() != null) {
            int remainingRuns = Math.max(0, match.getTarget() - match.getCurrentRuns());
            int remainingBalls = Math.max(0, match.getTotalOvers() * 6 - match.getCurrentLegalBalls());
            facts.add(String.format("Target: %d (Need %d off %d balls)", match.getTarget(), remainingRuns, remainingBalls));
        }

        String answer;
        if (q.contains("score") || q.contains("status") || q.contains("summary")) {
            answer = String.format("%s are currently %d/%d in %s overs against %s (run rate %.2f). Status: %s.",
                    match.getBattingTeam(), match.getCurrentRuns(), match.getCurrentWickets(),
                    match.getCurrentOversFormatted(), match.getBowlingTeam(),
                    match.getCurrentRunRate(), match.getStatus());
        } else if (q.contains("wicket") || q.contains("out") || q.contains("fall")) {
            List<String> wDetails = deliveries.stream()
                    .filter(Delivery::isWicket)
                    .map(d -> String.format("%s (%s by %s at %s)",
                            d.getDismissedPlayer() != null ? d.getDismissedPlayer() : d.getBatsman(),
                            d.getWicketType() != null ? d.getWicketType() : "OUT",
                            d.getBowler(), d.getOverBallLabel()))
                    .toList();
            answer = wDetails.isEmpty()
                    ? "No wickets have fallen yet in this match."
                    : String.format("Total wickets recorded: %d. %s.", wickets, String.join("; ", wDetails));
        } else if (q.contains("boundar") || q.contains("six") || q.contains("four")) {
            answer = String.format("So far there have been %d four(s) and %d six(es) (%d total boundaries).",
                    fours, sixes, fours + sixes);
        } else if (q.contains("rate") || q.contains("run rate") || q.contains("crr") || q.contains("rrr") || q.contains("target")) {
            if (match.getTarget() != null) {
                int remainingRuns = Math.max(0, match.getTarget() - match.getCurrentRuns());
                int remainingBalls = Math.max(0, match.getTotalOvers() * 6 - match.getCurrentLegalBalls());
                double rrr = remainingBalls > 0 ? Math.round(((remainingRuns * 6.0) / remainingBalls) * 100.0) / 100.0 : 0.0;
                answer = String.format("Current run rate is %.2f. Target is %d — %s need %d runs from %d balls (RRR %.2f).",
                        match.getCurrentRunRate(), match.getTarget(), match.getBattingTeam(), remainingRuns, remainingBalls, rrr);
            } else {
                answer = String.format("Current run rate is %.2f (%d runs in %s overs). This is the 1st innings, so no target is set yet.",
                        match.getCurrentRunRate(), match.getCurrentRuns(), match.getCurrentOversFormatted());
            }
        } else if (q.contains("extra") || q.contains("wide") || q.contains("no ball")) {
            answer = String.format("Total extra runs conceded so far: %d.", extras);
        } else if (q.contains("last") || q.contains("recent")) {
            if (deliveries.isEmpty()) {
                answer = "No deliveries have been bowled yet.";
            } else {
                Delivery last = deliveries.get(deliveries.size() - 1);
                answer = String.format("Latest delivery (#%d, %s): %s",
                        last.getSequence(), last.getOverBallLabel(), last.getCommentary());
            }
        } else if (q.contains("batter") || q.contains("batsman") || q.contains("bowler") || q.contains("crease")) {
            answer = String.format("At the crease: %s (striker) and %s (non-striker). Current bowler: %s.",
                    match.getStriker(), match.getNonStriker(), match.getCurrentBowler());
        } else if (q.contains("weather") || q.contains("career") || q.contains("who will win") || q.contains("predict") || q.contains("tomorrow") || q.contains("ranking") || q.contains("pitch")) {
            answer = "I cannot answer that question because it is not supported by the stored match statistics. Ask me about the score, wickets, boundaries, run rate, extras, crease players, or recent deliveries.";
        } else {
            answer = String.format("Based on stored match stats: %s are %d/%d (%s overs, CRR %.2f) vs %s. %d fours, %d sixes, %d wicket(s), %d extra(s) recorded across %d deliveries.",
                    match.getBattingTeam(), match.getCurrentRuns(), match.getCurrentWickets(),
                    match.getCurrentOversFormatted(), match.getCurrentRunRate(), match.getBowlingTeam(),
                    fours, sixes, wickets, extras, deliveries.size());
        }

        return new AskMatchResponse(question, answer, "GROUNDED_DETERMINISTIC_ENGINE", facts);
    }
}
