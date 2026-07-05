package com.chrona.parser;

import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

abstract class AbstractDocumentParser implements DocumentParser {
    private static final Pattern ISO_DATE = Pattern.compile("\\b(20\\d{2}-\\d{2}-\\d{2})\\b");

    protected ParsedDocument parsed(String filename, String content, String documentType) {
        return new ParsedDocument(titleFrom(filename, content), documentType, content, timestampFrom(content), filename);
    }

    protected boolean requested(String requestedType, String expectedType) {
        return requestedType != null && requestedType.equalsIgnoreCase(expectedType);
    }

    protected boolean containsAny(String value, String... terms) {
        String lower = value.toLowerCase();
        for (String term : terms) {
            if (lower.contains(term.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private String titleFrom(String filename, String content) {
        return content.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .findFirst()
                .orElse(filename);
    }

    private Instant timestampFrom(String content) {
        Matcher matcher = ISO_DATE.matcher(content);
        if (matcher.find()) {
            return Instant.parse(matcher.group(1) + "T00:00:00Z");
        }
        return Instant.now();
    }
}
