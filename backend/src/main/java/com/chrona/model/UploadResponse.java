package com.chrona.model;

import java.util.List;

public record UploadResponse(
        String message,
        List<MemoryNode> nodes,
        List<MemoryRelation> edges
) {
}
