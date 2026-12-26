package com.krikbuzz.live.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

public class AskDtos {

    public record AskRequest(
            @NotBlank(message = "Question cannot be empty")
            @Size(max = 250, message = "Question must be 250 characters or fewer")
            String question
    ) {}

    public record AskResponse(
            String answer,
            Map<String, Object> factsUsed,
            boolean grounded
    ) {}
}
