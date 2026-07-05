package com.chrona.model;

import java.time.Instant;
import java.util.Map;

public record MemoryNode(
        String id,
        String title,
        String type,
        String summary,
        Instant timestamp,
        String sourceDocument,
        Map<String, Object> metadata
) {
}
