package com.krikbuzz.live.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChatDtos {
    public record SendChatRequest(
            @NotBlank @Size(max = 300) String text
    ) {}
}
