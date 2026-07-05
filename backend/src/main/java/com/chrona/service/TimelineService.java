package com.chrona.service;

import com.chrona.cognee.CogneeClient;
import com.chrona.model.GraphResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
public class TimelineService {
    private final CogneeClient cogneeClient;

    public TimelineService(CogneeClient cogneeClient) {
        this.cogneeClient = cogneeClient;
    }

    public GraphResponse graphUntil(LocalDate date) {
        return cogneeClient.graphUntil(date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC));
    }
}
