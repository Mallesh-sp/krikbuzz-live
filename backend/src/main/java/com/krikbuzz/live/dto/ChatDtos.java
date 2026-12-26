package com.krikbuzz.live.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class ChatDtos {

    public record PostChatRequest(
            @NotBlank(message = "Message cannot be empty")
            @Size(max = 300, message = "Message must be 300 characters or fewer")
            String content
    ) {}

    public record ChatMessageDto(
            Long id,
            String username,
            String content,
            Instant createdAt
    ) {}
}
