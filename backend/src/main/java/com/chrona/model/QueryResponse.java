package com.chrona.model;

import java.util.List;

public record QueryResponse(
        String answer,
        List<String> graphPath,
        List<MemoryNode> supportingNodes
) {
}
