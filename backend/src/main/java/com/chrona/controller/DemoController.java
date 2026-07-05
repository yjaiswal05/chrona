package com.chrona.controller;

import com.chrona.model.GraphResponse;
import com.chrona.service.DemoDataService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class DemoController {
    private final DemoDataService demoDataService;

    public DemoController(DemoDataService demoDataService) {
        this.demoDataService = demoDataService;
    }

    @PostMapping("/seed")
    public GraphResponse seed() {
        return demoDataService.seedNimbusCommerce();
    }
}
