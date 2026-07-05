package com.chrona.cognee;

import com.chrona.model.MemoryNode;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GraphRetriever {
    private final CogneeClient cogneeClient;

    public GraphRetriever(CogneeClient cogneeClient) {
        this.cogneeClient = cogneeClient;
    }

    public List<MemoryNode> relevantMemories(String question) {
        return cogneeClient.search(question);
    }
}
