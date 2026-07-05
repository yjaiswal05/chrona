package com.chrona.llm;

import java.util.List;

public record ExtractedMemory(
        String title,
        String type,
        String summary,
        List<String> relatedTechnologies,
        List<String> decisionLines
) {
}
