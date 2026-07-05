package com.chrona.controller;

import com.chrona.model.QueryRequest;
import com.chrona.model.QueryResponse;
import com.chrona.service.QueryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/query")
public class QueryController {
    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @PostMapping
    public QueryResponse query(@RequestBody QueryRequest request) {
        return queryService.answer(request.question());
    }
}
