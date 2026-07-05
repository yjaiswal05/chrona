package com.chrona.parser;

import org.springframework.stereotype.Component;

@Component
public class MeetingParser extends AbstractDocumentParser {
    @Override
    public boolean supports(String requestedType, String filename, String content) {
        return requested(requestedType, "Meeting Transcript")
                || containsAny(filename + " " + content, "meeting", "transcript", "attendees", "agenda");
    }

    @Override
    public ParsedDocument parse(String filename, String content) {
        return parsed(filename, content, "Meeting");
    }
}
