package com.chrona.cognee;

import com.chrona.config.CogneeProperties;
import com.chrona.model.GraphResponse;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CloudCogneeClientTest {

    @Test
    void parsesGraphPayloadWithNodesAndEdges() {
        CogneeProperties properties = new CogneeProperties();
        properties.setApiKey("test-key");
        properties.setEndpoint("https://example.test");
        properties.setProjectId("demo-project");

        CloudCogneeClient client = new CloudCogneeClient(properties);

        Map<String, Object> payload = Map.of(
                "nodes", List.of(Map.of(
                        "id", "node-1",
                        "title", "Incident",
                        "type", "incident",
                        "summary", "A payment issue",
                        "timestamp", "2024-01-01T10:00:00Z",
                        "sourceDocument", "incident.txt",
                        "metadata", Map.of("owner", "ops")
                )),
                "edges", List.of(Map.of(
                        "source", "node-1",
                        "target", "node-2",
                        "relationType", "caused_by",
                        "confidence", 0.95,
                        "createdAt", "2024-01-01T10:05:00Z"
                ))
        );

        GraphResponse response = client.parseGraphPayload(payload);

        assertEquals(1, response.nodes().size());
        assertEquals("node-1", response.nodes().get(0).id());
        assertEquals("Incident", response.nodes().get(0).title());
        assertEquals(1, response.edges().size());
        assertEquals("caused_by", response.edges().get(0).relationType());
    }
}
