package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.ChatDtos.ChatMessageDto;
import com.krikbuzz.live.dto.ChatDtos.PostChatRequest;
import com.krikbuzz.live.exception.AppException;
import com.krikbuzz.live.model.ChatMessage;
import com.krikbuzz.live.model.MatchEntity;
import com.krikbuzz.live.model.User;
import com.krikbuzz.live.repository.ChatMessageRepository;
import com.krikbuzz.live.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.util.HtmlUtils;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

@Service
public class ChatService {

    private static final int MAX_MESSAGES_PER_WINDOW = 5;
    private static final Duration RATE_WINDOW = Duration.ofSeconds(10);

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final MatchService matchService;
    private final SlidingWindowRateLimiter rateLimiter;
    private final ModerationService moderationService;
    private final MatchEventBroadcaster broadcaster;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            UserRepository userRepository,
            MatchService matchService,
            SlidingWindowRateLimiter rateLimiter,
            ModerationService moderationService,
            MatchEventBroadcaster broadcaster
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.matchService = matchService;
        this.rateLimiter = rateLimiter;
        this.moderationService = moderationService;
        this.broadcaster = broadcaster;
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getRecentMessages(int limit) {
        MatchEntity match = matchService.getActiveDemoMatch();
        int safeLimit = Math.max(1, Math.min(limit, 100));
        List<ChatMessage> recent = chatMessageRepository.findByMatchIdOrderByCreatedAtDesc(
                match.getId(), PageRequest.of(0, safeLimit)
        );
        List<ChatMessageDto> dtos = recent.stream().map(this::toDto).toList();
        List<ChatMessageDto> ascending = new java.util.ArrayList<>(dtos);
        Collections.reverse(ascending);
        return ascending;
    }

    @Transactional
    public ChatMessageDto postMessage(String userEmail, PostChatRequest request) {
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "User not found"));

        if (!rateLimiter.tryAcquire("chat:" + user.getId(), MAX_MESSAGES_PER_WINDOW, RATE_WINDOW)) {
            throw new AppException(HttpStatus.TOO_MANY_REQUESTS,
                    "Rate limit exceeded: maximum 5 messages per 10 seconds.");
        }

        String rawContent = request.content().trim();
        if (moderationService.isMessageAbusive(rawContent)) {
            throw new AppException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Message rejected by moderation filter.");
        }

        String escaped = HtmlUtils.htmlEscape(rawContent);
        MatchEntity match = matchService.getActiveDemoMatch();

        ChatMessage saved = chatMessageRepository.save(
                new ChatMessage(match.getId(), user.getId(), user.getUsername(), escaped)
        );
        ChatMessageDto dto = toDto(saved);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                broadcaster.broadcastChatMessage(dto);
            }
        });

        return dto;
    }

    private ChatMessageDto toDto(ChatMessage m) {
        return new ChatMessageDto(m.getId(), m.getUsername(), m.getContent(), m.getCreatedAt());
    }
}
