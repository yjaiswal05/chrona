package com.chrona.config;

import com.chrona.cognee.CloudCogneeClient;
import com.chrona.cognee.CogneeClient;
import com.chrona.cognee.InMemoryCogneeClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class CogneeClientConfiguration {
    private static final Logger log = LoggerFactory.getLogger(CogneeClientConfiguration.class);

    @Bean
    public CogneeClient cogneeClient(CogneeProperties properties) {
        if (properties != null && properties.isConfigured()) {
            log.info("Cognee API key present — using CloudCogneeClient (endpoint={})", properties.getEndpoint());
            return new CloudCogneeClient(properties);
        }
        log.info("No Cognee API key found — using InMemoryCogneeClient");
        return new InMemoryCogneeClient();
    }
}
