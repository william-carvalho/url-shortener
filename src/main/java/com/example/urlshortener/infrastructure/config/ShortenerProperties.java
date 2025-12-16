package com.example.urlshortener.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "shortener")
public class ShortenerProperties {

    /**
     * Base URL that prefixes the short code when returning URLs to clients.
     * Example: https://short.local
     */
    private String baseUrl = "http://localhost:8080";

    /**
     * Default short code length. Must be positive.
     */
    private int codeLength = 7;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public int getCodeLength() {
        return codeLength;
    }

    public void setCodeLength(int codeLength) {
        this.codeLength = codeLength;
    }
}
