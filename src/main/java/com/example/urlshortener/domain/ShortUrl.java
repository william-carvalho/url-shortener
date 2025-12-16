package com.example.urlshortener.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "short_urls", indexes = {
        @Index(name = "idx_short_code", columnList = "shortCode", unique = true)
})
public class ShortUrl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String originalUrl;

    @Column(nullable = false, unique = true, length = 32)
    private String shortCode;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private long clickCount = 0L;

    protected ShortUrl() {
        // for JPA
    }

    public ShortUrl(String originalUrl, String shortCode) {
        this.originalUrl = Objects.requireNonNull(originalUrl, "originalUrl is required");
        this.shortCode = Objects.requireNonNull(shortCode, "shortCode is required");
    }

    public void incrementClickCount() {
        this.clickCount++;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public long getClickCount() {
        return clickCount;
    }
}
