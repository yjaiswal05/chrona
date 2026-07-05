package com.chrona.service;

import com.chrona.cognee.CogneeClient;
import com.chrona.cognee.MemoryMapper;
import com.chrona.llm.ExtractedMemory;
import com.chrona.llm.OllamaClient;
import com.chrona.model.UploadResponse;
import com.chrona.parser.ParsedDocument;
import com.chrona.parser.ParserRegistry;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class MemoryIngestionService {
    private final ParserRegistry parserRegistry;
    private final OllamaClient ollamaClient;
    private final MemoryMapper memoryMapper;
    private final CogneeClient cogneeClient;
    private final Tika tika = new Tika();

    public MemoryIngestionService(ParserRegistry parserRegistry, OllamaClient ollamaClient, MemoryMapper memoryMapper, CogneeClient cogneeClient) {
        this.parserRegistry = parserRegistry;
        this.ollamaClient = ollamaClient;
        this.memoryMapper = memoryMapper;
        this.cogneeClient = cogneeClient;
    }

    public UploadResponse ingest(MultipartFile file, String documentType, String title, String sourceDocument, String timestampIso, String datasetName) throws IOException {
        String content = extractText(file);
        String filename = Optional.ofNullable(file.getOriginalFilename()).orElse("uploaded-memory.txt");
        ParsedDocument parsedDocument = parserRegistry.parse(documentType, filename, content);

        // override parsed document fields with optional metadata from the upload form
        java.time.Instant ts = parsedDocument.timestamp();
        if (timestampIso != null && !timestampIso.isBlank()) {
            try {
                ts = java.time.OffsetDateTime.parse(timestampIso).toInstant();
            } catch (Exception ex) {
                try {
                    ts = java.time.Instant.parse(timestampIso);
                } catch (Exception ignored) {
                }
            }
        }
        String finalTitle = (title != null && !title.isBlank()) ? title : parsedDocument.title();
        String finalSource = (sourceDocument != null && !sourceDocument.isBlank()) ? sourceDocument : parsedDocument.sourceDocument();
        parsedDocument = new ParsedDocument(finalTitle, parsedDocument.documentType(), content, ts, finalSource);

        ExtractedMemory extractedMemory = ollamaClient.extract(parsedDocument);
        MemoryMapper.MappedMemory mappedMemory = memoryMapper.map(parsedDocument, extractedMemory);
        if (datasetName != null && !datasetName.isBlank()) {
            cogneeClient.save(mappedMemory.nodes(), mappedMemory.edges(), datasetName);
        } else {
            cogneeClient.save(mappedMemory.nodes(), mappedMemory.edges());
        }
        return new UploadResponse("Memory ingested into graph.", mappedMemory.nodes(), mappedMemory.edges());
    }

    private String extractText(MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        String detectedType = tika.detect(bytes);
        if (detectedType.startsWith("text/") || detectedType.equals("application/json")) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        try {
            return tika.parseToString(file.getInputStream());
        } catch (Exception ignored) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }
}
