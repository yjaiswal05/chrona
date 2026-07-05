package com.chrona.parser;

import org.springframework.stereotype.Component;

@Component
public class ADRParser extends AbstractDocumentParser {
    @Override
    public boolean supports(String requestedType, String filename, String content) {
        return requested(requestedType, "Architecture Decision Record")
                || requested(requestedType, "ADR")
                || containsAny(filename + " " + content, "adr", "architecture decision", "decision record", "status:");
    }

    @Override
    public ParsedDocument parse(String filename, String content) {
        return parsed(filename, content, "Architecture Document");
    }
}
