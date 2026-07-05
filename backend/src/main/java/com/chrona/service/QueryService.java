package com.chrona.service;

import com.chrona.cognee.GraphRetriever;
import com.chrona.llm.PromptBuilder;
import com.chrona.model.MemoryNode;
import com.chrona.model.QueryResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QueryService {
    private final GraphRetriever graphRetriever;
    private final PromptBuilder promptBuilder;

    public QueryService(GraphRetriever graphRetriever, PromptBuilder promptBuilder) {
        this.graphRetriever = graphRetriever;
        this.promptBuilder = promptBuilder;
    }

    public QueryResponse answer(String question) {
        List<MemoryNode> memories = graphRetriever.relevantMemories(question);
        if (question == null || question.isBlank() || memories.isEmpty()) {
            return new QueryResponse("I don't know.", List.of(), List.of());
        }

        promptBuilder.reasoningPrompt(question, memories);
        String answer = buildEvidenceOnlyAnswer(question, memories);
        return new QueryResponse(answer, memories.stream().map(MemoryNode::id).toList(), memories);
    }

    private String buildEvidenceOnlyAnswer(String question, List<MemoryNode> memories) {
        StringBuilder answer = new StringBuilder();
        answer.append("Based on the memory graph, here is the explainable path for: \"")
                .append(question)
                .append("\".\n");
        for (int index = 0; index < memories.size(); index++) {
            MemoryNode memory = memories.get(index);
            answer.append(index + 1)
                    .append(". ")
                    .append(memory.title())
                    .append(" (")
                    .append(memory.type())
                    .append("): ")
                    .append(memory.summary())
                    .append("\n");
        }
        return answer.toString().trim();
    }
}
