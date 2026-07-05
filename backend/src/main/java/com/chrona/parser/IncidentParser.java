package com.chrona.parser;

import org.springframework.stereotype.Component;

@Component
public class IncidentParser extends AbstractDocumentParser {
    @Override
    public boolean supports(String requestedType, String filename, String content) {
        return requested(requestedType, "Incident Report")
                || containsAny(filename + " " + content, "incident", "outage", "root cause", "severity");
    }

    @Override
    public ParsedDocument parse(String filename, String content) {
        return parsed(filename, content, "Incident");
    }
}
