package com.chrona.parser;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ParserRegistry {
    private final List<DocumentParser> parsers;

    public ParserRegistry(List<DocumentParser> parsers) {
        this.parsers = parsers;
    }

    public ParsedDocument parse(String requestedType, String filename, String content) {
        return parsers.stream()
                .filter(parser -> parser.supports(requestedType, filename, content))
                .findFirst()
                .orElseGet(() -> new MeetingParser())
                .parse(filename, content);
    }
}
