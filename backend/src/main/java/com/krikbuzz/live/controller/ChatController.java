package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.ChatDtos.ChatMessageDto;
import com.krikbuzz.live.dto.ChatDtos.PostChatRequest;
import com.krikbuzz.live.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/demo/chat")
@Tag(name = "Fan Chat", description = "Rate-limited, moderated live fan chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    @Operation(summary = "Get recent accepted fan chat messages")
    public ResponseEntity<List<ChatMessageDto>> getMessages(@RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(chatService.getRecentMessages(limit));
    }

    @PostMapping
    @Operation(summary = "Post a fan chat message (5/10s -> 429, abusive -> 422)")
    public ResponseEntity<ChatMessageDto> postMessage(
            @Valid @RequestBody PostChatRequest request,
            Authentication authentication
    ) {
        ChatMessageDto created = chatService.postMessage(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
