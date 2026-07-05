package com.chrona.model;

import java.util.List;

public record GraphResponse(
        List<MemoryNode> nodes,
        List<MemoryRelation> edges
) {
}
