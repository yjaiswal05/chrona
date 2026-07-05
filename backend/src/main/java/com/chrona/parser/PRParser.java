package com.chrona.parser;

import org.springframework.stereotype.Component;

@Component
public class PRParser extends AbstractDocumentParser {
    @Override
    public boolean supports(String requestedType, String filename, String content) {
        return requested(requestedType, "Pull Request Summary")
                || requested(requestedType, "PR")
                || containsAny(filename + " " + content, "pull request", "pr #", "merged", "reviewer");
    }

    @Override
    public ParsedDocument parse(String filename, String content) {
        return parsed(filename, content, "Pull Request");
    }
}
