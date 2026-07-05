package com.chrona.parser;

import java.time.Instant;

public record ParsedDocument(
        String title,
        String documentType,
        String content,
        Instant timestamp,
        String sourceDocument
) {
}
