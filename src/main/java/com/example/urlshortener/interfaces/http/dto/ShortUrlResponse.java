package com.example.urlshortener.interfaces.http.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ShortUrlResponse(
        @JsonProperty("short_url") String shortUrl,
        @JsonProperty("original_url") String originalUrl,
        long clicks
) {
}
