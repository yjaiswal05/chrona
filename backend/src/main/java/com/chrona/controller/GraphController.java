package com.chrona.controller;

import com.chrona.model.GraphResponse;
import com.chrona.model.MemoryNode;
import com.chrona.service.GraphService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GraphController {
    private final GraphService graphService;

    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping("/graph")
    public GraphResponse graph() {
        return graphService.graph();
    }

    @GetMapping("/node/{id}")
    public ResponseEntity<MemoryNode> node(@PathVariable String id) {
        return graphService.node(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
