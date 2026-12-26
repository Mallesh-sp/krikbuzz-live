package com.krikbuzz.live.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisMatchSubscriber {

    private static final Logger log = LoggerFactory.getLogger(RedisMatchSubscriber.class);

    private final SimpMessagingTemplate messagingTemplate;

    public RedisMatchSubscriber(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void onMessage(String message) {
        log.debug("Received Redis Pub/Sub match event");
        messagingTemplate.convertAndSend(MatchEventBroadcaster.TOPIC_MATCH_DEMO, message);
    }
}
