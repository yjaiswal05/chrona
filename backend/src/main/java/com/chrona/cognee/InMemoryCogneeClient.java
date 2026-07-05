package com.chrona.cognee;

import com.chrona.model.GraphResponse;
import com.chrona.model.MemoryNode;
import com.chrona.model.MemoryRelation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class InMemoryCogneeClient implements CogneeClient {
    private final Map<String, MemoryNode> nodes = new LinkedHashMap<>();
    private final List<MemoryRelation> edges = new ArrayList<>();

    @Override
    public synchronized void save(List<MemoryNode> newNodes, List<MemoryRelation> newEdges) {
        newNodes.forEach(node -> nodes.put(node.id(), node));
        for (MemoryRelation newEdge : newEdges) {
            boolean alreadyExists = edges.stream().anyMatch(edge ->
                    edge.source().equals(newEdge.source())
                            && edge.target().equals(newEdge.target())
                            && edge.relationType().equals(newEdge.relationType())
            );
            if (!alreadyExists) {
                edges.add(newEdge);
            }
        }
    }

    @Override
    public synchronized GraphResponse graph() {
        return new GraphResponse(List.copyOf(nodes.values()), List.copyOf(edges));
    }

    @Override
    public synchronized GraphResponse graphUntil(Instant selectedDate) {
        List<MemoryNode> filteredNodes = nodes.values().stream()
                .filter(node -> !node.timestamp().isAfter(selectedDate))
                .toList();
        Set<String> visibleIds = filteredNodes.stream().map(MemoryNode::id).collect(Collectors.toSet());
        List<MemoryRelation> filteredEdges = edges.stream()
                .filter(edge -> visibleIds.contains(edge.source()) && visibleIds.contains(edge.target()))
                .toList();
        return new GraphResponse(filteredNodes, filteredEdges);
    }

    @Override
    public synchronized Optional<MemoryNode> node(String id) {
        return Optional.ofNullable(nodes.get(id));
    }

    @Override
    public synchronized List<MemoryNode> search(String question) {
        String[] terms = question.toLowerCase(Locale.ROOT).split("\\W+");
        return nodes.values().stream()
                .filter(node -> matches(node, terms))
                .limit(8)
                .toList();
    }

    private boolean matches(MemoryNode node, String[] terms) {
        String haystack = (node.title() + " " + node.summary() + " " + node.type()).toLowerCase(Locale.ROOT);
        for (String term : terms) {
            if (term.length() > 2 && haystack.contains(term)) {
                return true;
            }
        }
        return false;
    }
}
