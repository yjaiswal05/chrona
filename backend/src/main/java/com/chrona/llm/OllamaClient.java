package com.chrona.llm;

import com.chrona.parser.ParsedDocument;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class OllamaClient {
    private static final List<String> KNOWN_TECHNOLOGIES = List.of(
            "PostgreSQL", "Redis", "Kafka", "React", "Spring Boot", "Ollama", "Cognee", "Qwen", "Maven", "Tailwind"
    );

    public ExtractedMemory extract(ParsedDocument document) {
        List<String> decisions = document.content().lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .filter(this::looksLikeDecision)
                .limit(6)
                .toList();

        List<String> technologies = KNOWN_TECHNOLOGIES.stream()
                .filter(technology -> document.content().toLowerCase(Locale.ROOT).contains(technology.toLowerCase(Locale.ROOT)))
                .toList();

        return new ExtractedMemory(
                document.title(),
                document.documentType(),
                summarize(document.content()),
                technologies,
                decisions
        );
    }

    private boolean looksLikeDecision(String line) {
        String value = line.toLowerCase(Locale.ROOT);
        return value.contains("decided")
                || value.contains("decision")
                || value.contains("approved")
                || value.contains("selected")
                || value.contains("chose")
                || value.contains("we will");
    }

    private String summarize(String content) {
        List<String> sentences = new ArrayList<>();
        for (String sentence : content.split("(?<=[.!?])\\s+")) {
            String trimmed = sentence.trim();
            if (!trimmed.isBlank()) {
                sentences.add(trimmed);
            }
            if (sentences.size() == 2) {
                break;
            }
        }
        return sentences.isEmpty() ? "Imported organizational memory." : String.join(" ", sentences);
    }
}
