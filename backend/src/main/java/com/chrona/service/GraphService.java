package com.chrona.service;

import com.chrona.cognee.CogneeClient;
import com.chrona.model.GraphResponse;
import com.chrona.model.MemoryNode;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GraphService {
    private final CogneeClient cogneeClient;

    public GraphService(CogneeClient cogneeClient) {
        this.cogneeClient = cogneeClient;
    }

    public GraphResponse graph() {
        return cogneeClient.graph();
    }

    public Optional<MemoryNode> node(String id) {
        return cogneeClient.node(id);
    }
}
