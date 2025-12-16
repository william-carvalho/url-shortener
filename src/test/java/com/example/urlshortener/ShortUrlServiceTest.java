package com.example.urlshortener;

import com.example.urlshortener.application.ShortUrlService;
import com.example.urlshortener.infrastructure.persistence.AccessLogRepository;
import com.example.urlshortener.infrastructure.persistence.ShortUrlRepository;
import com.example.urlshortener.interfaces.http.errors.ShortUrlNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ShortUrlServiceTest {

    @Autowired
    private ShortUrlService service;

    @Autowired
    private ShortUrlRepository shortUrlRepository;

    @Autowired
    private AccessLogRepository accessLogRepository;

    @Test
    @DisplayName("should create a short url with generated code and zero clicks")
    void createShortUrl() {
        var shortUrl = service.createShortUrl("https://example.com/page");

        assertThat(shortUrl.getId()).isNotNull();
        assertThat(shortUrl.getShortCode()).hasSizeGreaterThanOrEqualTo(6);
        assertThat(shortUrl.getClickCount()).isZero();
        assertThat(shortUrlRepository.findByShortCode(shortUrl.getShortCode())).isPresent();
    }

    @Test
    @DisplayName("should register access and increment click count")
    void registerAccessAndGet() {
        var shortUrl = service.createShortUrl("https://example.com/blog");

        var returned = service.registerAccessAndGet(shortUrl.getShortCode(), "127.0.0.1", "JUnit");

        assertThat(returned.getClickCount()).isEqualTo(1);
        assertThat(shortUrlRepository.findByShortCode(shortUrl.getShortCode()))
                .get()
                .extracting(s -> s.getClickCount())
                .isEqualTo(1L);
        assertThat(accessLogRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("should throw when deleting unknown short code")
    void deleteUnknown() {
        assertThatThrownBy(() -> service.delete("missing"))
                .isInstanceOf(ShortUrlNotFoundException.class);
    }
}
