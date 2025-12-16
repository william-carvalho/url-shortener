package com.example.urlshortener.interfaces.http.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record CreateShortUrlRequest(
        @NotBlank(message = "url is required")
        @URL(message = "url must be valid")
        String url
) {
}
