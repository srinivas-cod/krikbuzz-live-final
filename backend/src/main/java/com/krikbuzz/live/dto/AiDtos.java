package com.krikbuzz.live.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class AiDtos {
    public record AskMatchRequest(
            @NotBlank @Size(max = 400) String question
    ) {}

    public record AskMatchResponse(
            String question,
            String answer,
            String source,
            List<String> groundedFacts
    ) {}
}
