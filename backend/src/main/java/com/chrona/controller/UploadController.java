package com.chrona.controller;

import com.chrona.model.UploadResponse;
import com.chrona.service.MemoryIngestionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/upload")
public class UploadController {
    private final MemoryIngestionService memoryIngestionService;

    public UploadController(MemoryIngestionService memoryIngestionService) {
        this.memoryIngestionService = memoryIngestionService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResponse upload(
            @RequestParam("document") MultipartFile document,
            @RequestParam(value = "documentType", required = false) String documentType,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "sourceDocument", required = false) String sourceDocument,
            @RequestParam(value = "timestamp", required = false) String timestamp,
            @RequestParam(value = "datasetName", required = false) String datasetName
    ) throws IOException {
        return memoryIngestionService.ingest(document, documentType, title, sourceDocument, timestamp, datasetName);
    }
}
