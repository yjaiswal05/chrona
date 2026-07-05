package com.chrona.model;

import java.time.Instant;

public record MemoryRelation(
        String source,
        String target,
        String relationType,
        double confidence,
        Instant createdAt
) {
}
