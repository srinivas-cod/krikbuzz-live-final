package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.AiDtos.AskMatchRequest;
import com.krikbuzz.live.dto.AiDtos.AskMatchResponse;
import com.krikbuzz.live.service.AskMatchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches/{matchId}/ask")
public class AiController {
    private final AskMatchService askMatchService;

    public AiController(AskMatchService askMatchService) {
        this.askMatchService = askMatchService;
    }

    @PostMapping
    public AskMatchResponse askMatch(
            @PathVariable String matchId,
            @Valid @RequestBody AskMatchRequest request
    ) {
        return askMatchService.ask(matchId, request.question());
    }
}
