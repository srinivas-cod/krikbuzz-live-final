package com.krikbuzz.live;

import com.krikbuzz.live.dto.MatchDtos.CreateMatchRequest;
import com.krikbuzz.live.dto.MatchDtos.RecordDeliveryRequest;
import com.krikbuzz.live.model.ExtraType;
import com.krikbuzz.live.service.MatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ScoringActionsTests {

    @Autowired
    private MatchService matchService;

    @Test
    void everyQuickScoringActionRecordsExactlyOneCorrectDelivery() {
        var match = matchService.createMatch(new CreateMatchRequest(
                "Scoring Matrix Test", "IND", "AUS", "Test Stadium", 5, "S1", "S2", "B1"
        ));
        String id = match.id();

        // Action: 0
        var d1 = matchService.recordDelivery(id, new RecordDeliveryRequest(0, ExtraType.NONE, 0, false, null, null, null, null, "S1", "B1"));
        assertEquals(1L, d1.getSequence());
        assertEquals(0, d1.getTotalRuns());
        assertTrue(d1.isLegalDelivery());
        assertFalse(d1.isWicket());
        assertEquals(ExtraType.NONE, d1.getExtraType());

        // Action: 1
        var d2 = matchService.recordDelivery(id, new RecordDeliveryRequest(1, ExtraType.NONE, 0, false, null, null, null, null, "S1", "B1"));
        assertEquals(2L, d2.getSequence());
        assertEquals(1, d2.getTotalRuns());
        assertEquals(1, d2.getRunsOffBat());
        assertTrue(d2.isLegalDelivery());
        assertFalse(d2.isWicket());
        assertEquals(ExtraType.NONE, d2.getExtraType());
        assertEquals(1, matchService.getMatch(id).currentRuns());
        assertEquals(0, matchService.getMatch(id).currentWickets());
        assertEquals("0.2", matchService.getMatch(id).currentOvers());

        // Action: 2
        var d3 = matchService.recordDelivery(id, new RecordDeliveryRequest(2, ExtraType.NONE, 0, false, null, null, null, null, "S2", "B1"));
        assertEquals(3L, d3.getSequence());
        assertEquals(2, d3.getTotalRuns());
        assertTrue(d3.isLegalDelivery());

        // Action: 3
        var d4 = matchService.recordDelivery(id, new RecordDeliveryRequest(3, ExtraType.NONE, 0, false, null, null, null, null, "S2", "B1"));
        assertEquals(4L, d4.getSequence());
        assertEquals(3, d4.getTotalRuns());
        assertTrue(d4.isLegalDelivery());

        // Action: 4
        var d5 = matchService.recordDelivery(id, new RecordDeliveryRequest(4, ExtraType.NONE, 0, false, null, null, null, null, "S1", "B1"));
        assertEquals(5L, d5.getSequence());
        assertEquals(4, d5.getTotalRuns());
        assertTrue(d5.isLegalDelivery());

        // Action: 6
        var d6 = matchService.recordDelivery(id, new RecordDeliveryRequest(6, ExtraType.NONE, 0, false, null, null, null, null, "S1", "B1"));
        assertEquals(6L, d6.getSequence());
        assertEquals(6, d6.getTotalRuns());
        assertTrue(d6.isLegalDelivery());
        assertEquals(16, matchService.getMatch(id).currentRuns());
        assertEquals("1.0", matchService.getMatch(id).currentOvers());

        // Action: WD (must NOT increment legal ball count)
        var d7 = matchService.recordDelivery(id, new RecordDeliveryRequest(0, ExtraType.WIDE, 1, false, null, null, null, null, "S2", "B2"));
        assertEquals(7L, d7.getSequence());
        assertEquals(1, d7.getTotalRuns());
        assertEquals(ExtraType.WIDE, d7.getExtraType());
        assertFalse(d7.isLegalDelivery());
        assertEquals(17, matchService.getMatch(id).currentRuns());
        assertEquals("1.0", matchService.getMatch(id).currentOvers());

        // Action: NB (must NOT increment legal ball count)
        var d8 = matchService.recordDelivery(id, new RecordDeliveryRequest(0, ExtraType.NO_BALL, 1, false, null, null, null, null, "S2", "B2"));
        assertEquals(8L, d8.getSequence());
        assertEquals(1, d8.getTotalRuns());
        assertEquals(ExtraType.NO_BALL, d8.getExtraType());
        assertFalse(d8.isLegalDelivery());
        assertEquals(18, matchService.getMatch(id).currentRuns());
        assertEquals("1.0", matchService.getMatch(id).currentOvers());

        // Action: WICKET (must increment wickets exactly once and legal balls once)
        var d9 = matchService.recordDelivery(id, new RecordDeliveryRequest(0, ExtraType.NONE, 0, true, "CAUGHT", "S2", "S3", null, "S2", "B2"));
        assertEquals(9L, d9.getSequence());
        assertEquals(0, d9.getTotalRuns());
        assertTrue(d9.isWicket());
        assertTrue(d9.isLegalDelivery());
        assertEquals(18, matchService.getMatch(id).currentRuns());
        assertEquals(1, matchService.getMatch(id).currentWickets());
        assertEquals("1.1", matchService.getMatch(id).currentOvers());

        // Total deliveries stored must be exactly 9 with monotonic sequences 1..9
        var all = matchService.getDeliveries(id, 0L);
        assertEquals(9, all.size());
        for (int i = 0; i < 9; i++) {
            assertEquals(i + 1L, all.get(i).getSequence());
        }
    }
}
