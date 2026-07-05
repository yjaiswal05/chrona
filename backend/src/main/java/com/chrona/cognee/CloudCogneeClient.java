package com.chrona.cognee;

import com.chrona.config.CogneeProperties;
import com.chrona.model.GraphResponse;
import com.chrona.model.MemoryNode;
import com.chrona.model.MemoryRelation;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class CloudCogneeClient implements CogneeClient {
    private static final Logger log = LoggerFactory.getLogger(CloudCogneeClient.class);

    private final CogneeProperties properties;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final InMemoryCogneeClient fallback = new InMemoryCogneeClient();
    private String datasetId;

    public CloudCogneeClient(CogneeProperties properties) {
        this(properties, HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .build());
    }

    public CloudCogneeClient(CogneeProperties properties, HttpClient httpClient) {
        this.properties = properties;
        this.httpClient = httpClient;
    }

    @PostConstruct
    public void initializeFromCloud() {
        if (!isConfigured()) {
            return;
        }
        try {
            GraphResponse initialGraph = graph();
            fallback.save(initialGraph.nodes(), initialGraph.edges());
            log.info("Preloaded {} nodes and {} edges from Cognee Cloud on startup", initialGraph.nodes().size(), initialGraph.edges().size());
        } catch (Exception ex) {
            log.warn("Could not preload graph from Cognee Cloud on startup", ex);
        }
    }

    @Override
    public synchronized void save(List<MemoryNode> newNodes, List<MemoryRelation> newEdges) {
        fallback.save(newNodes, newEdges);
        if (!isConfigured()) {
            return;
        }

        String content = buildKnowledgeText(newNodes, newEdges);
        try {
            remember(content, resolveDatasetName());
        } catch (Exception ex) {
            log.warn("Cognee Cloud ingestion failed, falling back to local memory", ex);
        }
    }

    @Override
    public synchronized void save(List<MemoryNode> newNodes, List<MemoryRelation> newEdges, String datasetName) {
        fallback.save(newNodes, newEdges);
        if (!isConfigured()) {
            return;
        }

        String content = buildKnowledgeText(newNodes, newEdges);
        try {
            remember(content, datasetName);
        } catch (Exception ex) {
            log.warn("Cognee Cloud ingestion failed (datasetName provided), falling back to local memory", ex);
        }
    }

    @Override
    public synchronized GraphResponse graph() {
        if (isConfigured()) {
            try {
                GraphResponse remoteGraph = fetchRemoteGraph();
                if (remoteGraph != null && (!remoteGraph.nodes().isEmpty() || !remoteGraph.edges().isEmpty())) {
                    return remoteGraph;
                }
            } catch (Exception ex) {
                log.warn("Cognee Cloud graph lookup failed, falling back to local memory", ex);
            }
        }
        return fallback.graph();
    }

    @Override
    public synchronized GraphResponse graphUntil(Instant selectedDate) {
        return fallback.graphUntil(selectedDate);
    }

    @Override
    public synchronized Optional<MemoryNode> node(String id) {
        return fallback.node(id);
    }

    @Override
    public synchronized List<MemoryNode> search(String question) {
        if (isConfigured()) {
            try {
                recall(question);
            } catch (Exception ex) {
                log.warn("Cognee Cloud search failed, falling back to local memory", ex);
            }
        }
        return fallback.search(question);
    }

    GraphResponse parseGraphPayload(Map<String, Object> payload) {
        List<MemoryNode> nodes = new ArrayList<>();
        List<MemoryRelation> edges = new ArrayList<>();

        Object rawNodes = payload.get("nodes");
        if (rawNodes instanceof List<?> listedNodes) {
            for (Object item : listedNodes) {
                if (item instanceof Map<?, ?> rawNode) {
                    nodes.add(toNode((Map<String, Object>) rawNode));
                }
            }
        }

        Object rawEdges = payload.get("edges");
        if (rawEdges instanceof List<?> listedEdges) {
            for (Object item : listedEdges) {
                if (item instanceof Map<?, ?> rawEdge) {
                    edges.add(toRelation((Map<String, Object>) rawEdge));
                }
            }
        }

        return new GraphResponse(nodes, edges);
    }

    private GraphResponse fetchRemoteGraph() throws IOException, InterruptedException {
        String resolvedDatasetId = resolveDatasetId();
        if (resolvedDatasetId == null || resolvedDatasetId.isBlank()) {
            return null;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl("/api/v1/datasets/" + resolvedDatasetId + "/graph/")))
                .header("Accept", "application/json")
                .header("X-Api-Key", properties.getApiKey())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() >= 400) {
            throw new IOException("Cognee graph request failed with status " + response.statusCode() + ": " + response.body());
        }

        String body = response.body();
        log.info("Cognee graph response status={} bodyLength={} for dataset {}", response.statusCode(), body == null ? 0 : body.length(), resolvedDatasetId);
        if (body == null || body.isBlank()) {
            log.info("Cognee graph endpoint returned no content for dataset {}", resolvedDatasetId);
            return new GraphResponse(List.of(), List.of());
        }

        Map<String, Object> payload = objectMapper.readValue(body, new TypeReference<>() {
        });
        return parseGraphPayload(payload);
    }

    private String resolveDatasetId() throws IOException, InterruptedException {
        if (datasetId != null && !datasetId.isBlank()) {
            return datasetId;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl("/api/v1/datasets/")))
                .header("Accept", "application/json")
                .header("X-Api-Key", properties.getApiKey())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() >= 400) {
            throw new IOException("Cognee dataset lookup failed with status " + response.statusCode() + ": " + response.body());
        }

        List<Map<String, Object>> datasets = objectMapper.readValue(response.body(), new TypeReference<>() {
        });
        for (Map<String, Object> dataset : datasets) {
            String name = stringValue(dataset, "name");
            String id = stringValue(dataset, "id");
            if (name != null && name.equals(resolveDatasetName())) {
                datasetId = id;
                return id;
            }
        }

        if (datasets.size() == 1) {
            Map<String, Object> onlyDataset = datasets.get(0);
            datasetId = stringValue(onlyDataset, "id");
            log.info("Using single Cognee dataset '{}' with id {}", stringValue(onlyDataset, "name"), datasetId);
            return datasetId;
        }

        log.warn("No Cognee dataset matching '{}' found. Available datasets: {}",
                resolveDatasetName(), datasets.stream().map(dataset -> stringValue(dataset, "name")).toList());
        return null;
    }

    private void remember(String content, String datasetName) throws IOException, InterruptedException {
        String boundary = UUID.randomUUID().toString();
        String body = buildMultipartBody(boundary, content, datasetName);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl("/api/v1/remember")))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .header("X-Api-Key", properties.getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() >= 400) {
            throw new IOException("Cognee remember request failed with status " + response.statusCode() + ": " + response.body());
        }

        Map<String, Object> payload = objectMapper.readValue(response.body(), new TypeReference<>() {
        });
        datasetId = stringValue(payload, "dataset_id");
        if (datasetId == null || datasetId.isBlank()) {
            datasetId = stringValue(payload, "datasetId");
        }
        if (datasetId == null || datasetId.isBlank()) {
            datasetId = stringValue(payload, "id");
        }
    }

    private void recall(String question) throws IOException, InterruptedException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("query", question);
        payload.put("search_type", "GRAPH_COMPLETION");
        payload.put("top_k", 8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl("/api/v1/recall")))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("X-Api-Key", properties.getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() >= 400) {
            throw new IOException("Cognee recall request failed with status " + response.statusCode() + ": " + response.body());
        }
    }

    private String buildKnowledgeText(List<MemoryNode> newNodes, List<MemoryRelation> newEdges) {
        StringBuilder builder = new StringBuilder();
        builder.append("Chrona knowledge import\n");
        for (MemoryNode node : newNodes) {
            builder.append("- Node ")
                    .append(node.title())
                    .append(" [")
                    .append(node.type())
                    .append("] : ")
                    .append(node.summary())
                    .append("\n");
        }
        for (MemoryRelation edge : newEdges) {
            builder.append("- Relation ")
                    .append(edge.source())
                    .append(" ")
                    .append(edge.relationType())
                    .append(" ")
                    .append(edge.target())
                    .append("\n");
        }
        return builder.toString();
    }

    private String buildMultipartBody(String boundary, String content, String datasetName) {
        StringBuilder body = new StringBuilder();
        body.append("--")
                .append(boundary)
                .append("\r\n")
                .append("Content-Disposition: form-data; name=\"data\"; filename=\"memory.txt\"\r\n")
                .append("Content-Type: text/plain\r\n\r\n")
                .append(content)
                .append("\r\n");

        body.append("--")
                .append(boundary)
                .append("\r\n")
                .append("Content-Disposition: form-data; name=\"datasetName\"\r\n\r\n")
                .append(datasetName)
                .append("\r\n");

        body.append("--")
                .append(boundary)
                .append("\r\n")
                .append("Content-Disposition: form-data; name=\"run_in_background\"\r\n\r\n")
                .append("false")
                .append("\r\n");

        body.append("--")
                .append(boundary)
                .append("--\r\n");
        return body.toString();
    }

    private String buildUrl(String path) {
        String endpoint = Optional.ofNullable(properties.getEndpoint()).filter(value -> !value.isBlank()).orElse("https://api.cognee.ai");
        return endpoint.replaceAll("/$", "") + path;
    }

    private String resolveDatasetName() {
        String explicitDatasetName = Optional.ofNullable(properties.getDatasetName())
                .filter(value -> !value.isBlank())
                .orElse(null);
        if (explicitDatasetName != null) {
            return explicitDatasetName;
        }

        return Optional.ofNullable(properties.getProjectId())
                .filter(value -> !value.isBlank())
                .map(value -> "chrona-" + value)
                .orElse("default_dataset");
    }

    private boolean isConfigured() {
        return properties != null && properties.isConfigured();
    }

    private String stringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? null : value.toString();
    }

    private MemoryNode toNode(Map<String, Object> payload) {
        Instant timestamp = parseInstant(payload.get("timestamp"));
        Map<String, Object> metadata = new LinkedHashMap<>();
        Object rawMetadata = payload.get("metadata");
        if (rawMetadata instanceof Map<?, ?> map) {
            map.forEach((key, value) -> metadata.put(String.valueOf(key), value));
        }

        Object properties = payload.get("properties");
        if (properties instanceof Map<?, ?> propertyMap) {
            propertyMap.forEach((key, value) -> metadata.put(String.valueOf(key), value));
        }

        String title = firstNonBlank(stringValue(payload, "title"), stringValue(payload, "label"), stringValue(payload, "name"));
        String type = firstNonBlank(stringValue(payload, "type"), stringValue(payload, "nodeType"), "Node");
        String summary = firstNonBlank(stringValue(payload, "summary"), stringValue(payload, "description"), stringValue(payload, "content"));
        String sourceDocument = firstNonBlank(stringValue(payload, "sourceDocument"), stringValue(payload, "source"));

        return new MemoryNode(
                stringValue(payload, "id"),
                title,
                type,
                summary,
                timestamp,
                sourceDocument,
                metadata
        );
    }

    private MemoryRelation toRelation(Map<String, Object> payload) {
        return new MemoryRelation(
                stringValue(payload, "source"),
                stringValue(payload, "target"),
                firstNonBlank(stringValue(payload, "relationType"), stringValue(payload, "label"), "RELATED_TO"),
                parseDouble(payload.get("confidence")),
                parseInstant(payload.get("createdAt"))
        );
    }

    private Instant parseInstant(Object rawValue) {
        if (rawValue == null) {
            return Instant.now();
        }
        if (rawValue instanceof Instant instant) {
            return instant;
        }
        if (rawValue instanceof Number number) {
            return Instant.ofEpochMilli(number.longValue());
        }
        if (rawValue instanceof String value) {
            try {
                return OffsetDateTime.parse(value).toInstant();
            } catch (DateTimeParseException ignored) {
                return Instant.parse(value);
            }
        }
        return Instant.now();
    }

    private double parseDouble(Object rawValue) {
        if (rawValue instanceof Number number) {
            return number.doubleValue();
        }
        if (rawValue instanceof String value) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException ignored) {
                return 0.0;
            }
        }
        return 0.0;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
