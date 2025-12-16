package com.example.urlshortener.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "access_logs", indexes = {
        @Index(name = "idx_access_short_url", columnList = "short_url_id")
})
public class AccessLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "short_url_id")
    private ShortUrl shortUrl;

    @Column(nullable = false, length = 128)
    private String ipAddress;

    @Column(nullable = false, length = 255)
    private String userAgent;

    @Column(nullable = false, updatable = false)
    private Instant accessedAt = Instant.now();

    protected AccessLog() {
        // for JPA
    }

    public AccessLog(ShortUrl shortUrl, String ipAddress, String userAgent) {
        this.shortUrl = shortUrl;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }

    public Long getId() {
        return id;
    }

    public ShortUrl getShortUrl() {
        return shortUrl;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public Instant getAccessedAt() {
        return accessedAt;
    }
}
