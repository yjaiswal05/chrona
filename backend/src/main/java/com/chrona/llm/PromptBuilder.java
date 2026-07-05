package com.chrona.llm;

import com.chrona.model.MemoryNode;
import com.chrona.parser.ParsedDocument;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromptBuilder {
    public String extractionPrompt(ParsedDocument document) {
        return """
                Extract decisions, entities, relationships, and timestamps.
                Return JSON only.
                Document type: %s
                Document:
                %s
                """.formatted(document.documentType(), document.content());
    }

    public String reasoningPrompt(String question, List<MemoryNode> memories) {
        return """
                Answer ONLY using supplied memories.
                Never invent facts. If information is missing respond "I don't know."
                Explain reasoning step by step.
                Question: %s
                Memories: %s
                """.formatted(question, memories);
    }
}
