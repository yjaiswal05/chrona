package com.chrona.cognee;

import com.chrona.model.GraphResponse;
import com.chrona.model.MemoryNode;
import com.chrona.model.MemoryRelation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CogneeClient {
    void save(List<MemoryNode> nodes, List<MemoryRelation> edges);

    default void save(List<MemoryNode> nodes, List<MemoryRelation> edges, String datasetName) {
        save(nodes, edges);
    }

    GraphResponse graph();

    GraphResponse graphUntil(Instant selectedDate);

    Optional<MemoryNode> node(String id);

    List<MemoryNode> search(String question);
}
