package com.example.urlshortener.application;

import com.example.urlshortener.domain.AccessLog;
import com.example.urlshortener.domain.ShortUrl;
import com.example.urlshortener.infrastructure.config.ShortenerProperties;
import com.example.urlshortener.infrastructure.persistence.AccessLogRepository;
import com.example.urlshortener.infrastructure.persistence.ShortUrlRepository;
import com.example.urlshortener.interfaces.http.errors.ShortUrlNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShortUrlService {

    private final ShortUrlRepository shortUrlRepository;
    private final AccessLogRepository accessLogRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final ShortenerProperties properties;

    public ShortUrlService(ShortUrlRepository shortUrlRepository,
                           AccessLogRepository accessLogRepository,
                           ShortCodeGenerator shortCodeGenerator,
                           ShortenerProperties properties) {
        this.shortUrlRepository = shortUrlRepository;
        this.accessLogRepository = accessLogRepository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.properties = properties;
    }

    @Transactional
    public ShortUrl createShortUrl(String originalUrl) {
        String shortCode = generateUniqueCode();
        ShortUrl shortUrl = new ShortUrl(originalUrl, shortCode);
        return shortUrlRepository.save(shortUrl);
    }

    @Transactional(readOnly = true)
    public List<ShortUrl> listAll() {
        return shortUrlRepository.findAll();
    }

    @Transactional
    public void delete(String shortCode) {
        ShortUrl shortUrl = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
        shortUrlRepository.delete(shortUrl);
    }

    @Transactional
    public ShortUrl registerAccessAndGet(String shortCode, String ipAddress, String userAgent) {
        ShortUrl shortUrl = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
        shortUrl.incrementClickCount();
        shortUrlRepository.save(shortUrl);
        accessLogRepository.save(new AccessLog(shortUrl, ipAddress, userAgent));
        return shortUrl;
    }

    public String buildShortUrl(String shortCode) {
        return properties.getBaseUrl().replaceAll("/$", "") + "/" + shortCode;
    }

    private String generateUniqueCode() {
        int attempts = 0;
        while (attempts < 5) {
            String code = shortCodeGenerator.generate(properties.getCodeLength());
            if (!shortUrlRepository.existsByShortCode(code)) {
                return code;
            }
            attempts++;
        }
        throw new IllegalStateException("Could not generate unique short code after retries");
    }
}
