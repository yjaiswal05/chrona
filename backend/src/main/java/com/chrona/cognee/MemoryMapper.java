package com.chrona.cognee;

import com.chrona.llm.ExtractedMemory;
import com.chrona.model.MemoryNode;
import com.chrona.model.MemoryRelation;
import com.chrona.parser.ParsedDocument;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class MemoryMapper {
    public MappedMemory map(ParsedDocument document, ExtractedMemory extraction) {
        List<MemoryNode> nodes = new ArrayList<>();
        List<MemoryRelation> edges = new ArrayList<>();

        MemoryNode source = node(document.title(), document.documentType(), extraction.summary(), document);
        nodes.add(source);

        for (String decision : extraction.decisionLines()) {
            MemoryNode decisionNode = node(decision, "Decision", decision, document);
            nodes.add(decisionNode);
            edges.add(relation(source.id(), decisionNode.id(), "DISCUSSED_IN", 0.82));
        }

        for (String technology : extraction.relatedTechnologies()) {
            MemoryNode technologyNode = node(technology, "Technology", "Technology referenced by " + document.title(), document);
            nodes.add(technologyNode);
            edges.add(relation(source.id(), technologyNode.id(), "REFERENCES", 0.74));
        }

        return new MappedMemory(nodes, edges);
    }

    private MemoryNode node(String title, String type, String summary, ParsedDocument document) {
        return new MemoryNode(
                UUID.randomUUID().toString(),
                title,
                type,
                summary,
                document.timestamp(),
                document.sourceDocument(),
                Map.of("ingestedAt", Instant.now().toString())
        );
    }

    private MemoryRelation relation(String source, String target, String type, double confidence) {
        return new MemoryRelation(source, target, type, confidence, Instant.now());
    }

    public record MappedMemory(List<MemoryNode> nodes, List<MemoryRelation> edges) {
    }
}
