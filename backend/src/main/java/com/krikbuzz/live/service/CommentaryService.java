package com.krikbuzz.live.service;

import com.krikbuzz.live.model.Delivery;
import com.krikbuzz.live.model.ExtraType;
import com.krikbuzz.live.model.Match;
import org.springframework.stereotype.Service;

@Service
public class CommentaryService {

    public record CommentaryResult(String text, String source) {}

    /**
     * Generates ball-by-ball commentary using an honest deterministic fallback.
     * When an external AI provider is configured later, it can be plugged in here.
     */
    public CommentaryResult generateCommentary(Match match, Delivery delivery) {
        String label = delivery.getOverBallLabel();
        String bowler = delivery.getBowler();
        String batsman = delivery.getBatsman();

        String text;
        if (delivery.isWicket()) {
            String wType = (delivery.getWicketType() != null && !delivery.getWicketType().isBlank())
                    ? delivery.getWicketType()
                    : "OUT";
            String dismissed = (delivery.getDismissedPlayer() != null && !delivery.getDismissedPlayer().isBlank())
                    ? delivery.getDismissedPlayer()
                    : batsman;
            text = String.format("%s %s to %s — WICKET! %s (%s). Score moves to %d/%d.",
                    label, bowler, batsman, dismissed, wType, match.getCurrentRuns(), match.getCurrentWickets());
        } else if (delivery.getExtraType() == ExtraType.WIDE) {
            text = String.format("%s %s to %s — WIDE ball (+%d extra). Extra delivery to come.",
                    label, bowler, batsman, delivery.getTotalRuns());
        } else if (delivery.getExtraType() == ExtraType.NO_BALL) {
            text = String.format("%s %s to %s — NO BALL! %d total run(s) added, free hit pressure on %s.",
                    label, bowler, batsman, delivery.getTotalRuns(), bowler);
        } else if (delivery.getExtraType() == ExtraType.BYE || delivery.getExtraType() == ExtraType.LEG_BYE) {
            text = String.format("%s %s to %s — %d %s taken as the batters scamper through.",
                    label, bowler, batsman, delivery.getTotalRuns(),
                    delivery.getExtraType() == ExtraType.BYE ? "bye(s)" : "leg bye(s)");
        } else if (delivery.getRunsOffBat() == 6) {
            text = String.format("%s %s to %s — SIX! Massive strike over the ropes! %d/%d.",
                    label, bowler, batsman, match.getCurrentRuns(), match.getCurrentWickets());
        } else if (delivery.getRunsOffBat() == 4) {
            text = String.format("%s %s to %s — FOUR! Timed cleanly into the gap for a boundary.",
                    label, bowler, batsman);
        } else if (delivery.getRunsOffBat() == 0) {
            text = String.format("%s %s to %s — Dot ball. Tight line keeping the pressure on.",
                    label, bowler, batsman);
        } else {
            text = String.format("%s %s to %s — %d run(s) added. Smart rotation of the strike.",
                    label, bowler, batsman, delivery.getRunsOffBat());
        }

        return new CommentaryResult(text, "DETERMINISTIC_FALLBACK");
    }
}
