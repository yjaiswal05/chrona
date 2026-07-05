package com.chrona.parser;

public interface DocumentParser {
    boolean supports(String requestedType, String filename, String content);

    ParsedDocument parse(String filename, String content);
}
