package com.krikbuzz.live.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class LocalModerationFilter {

    private static final List<String> BLOCKED_TERMS = List.of(
            "idiot", "stupid", "moron", "loser", "hate you",
            "kill yourself", "trash player", "match fixing", "scam",
            "fuck", "shit", "bastard", "bitch", "asshole"
    );

    private static final List<Pattern> BLOCKED_PATTERNS = BLOCKED_TERMS.stream()
            .map(term -> Pattern.compile("\\b" + Pattern.quote(term) + "\\b", Pattern.CASE_INSENSITIVE))
            .toList();

    public boolean isAbusive(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        String normalized = text.toLowerCase(Locale.ROOT)
                .replaceAll("[@4]", "a")
                .replaceAll("[1!]", "i")
                .replaceAll("[3]", "e")
                .replaceAll("[0]", "o")
                .replaceAll("[$5]", "s");

        for (Pattern pattern : BLOCKED_PATTERNS) {
            if (pattern.matcher(text).find() || pattern.matcher(normalized).find()) {
                return true;
            }
        }
        return false;
    }
}
