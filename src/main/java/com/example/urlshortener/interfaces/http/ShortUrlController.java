package com.example.urlshortener.interfaces.http;

import com.example.urlshortener.application.ShortUrlService;
import com.example.urlshortener.domain.ShortUrl;
import com.example.urlshortener.interfaces.http.dto.CreateShortUrlRequest;
import com.example.urlshortener.interfaces.http.dto.ShortUrlResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping
public class ShortUrlController {

    private final ShortUrlService service;

    public ShortUrlController(ShortUrlService service) {
        this.service = service;
    }

    @PostMapping("/api/shorten")
    public ResponseEntity<ShortUrlResponse> create(@Valid @RequestBody CreateShortUrlRequest request) {
        ShortUrl shortUrl = service.createShortUrl(request.url());
        ShortUrlResponse response = toResponse(shortUrl);
        return ResponseEntity.created(URI.create(response.shortUrl())).body(response);
    }

    @GetMapping("/api/links")
    public List<ShortUrlResponse> list() {
        return service.listAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @DeleteMapping("/api/links/{shortCode}")
    public ResponseEntity<?> delete(@PathVariable String shortCode) {
        service.delete(shortCode);
        return ResponseEntity.ok().body(new MessageResponse("Link deleted successfully"));
    }

    @GetMapping("/{shortCode}")
    public RedirectView redirect(@PathVariable String shortCode, HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        String userAgent = request.getHeader("User-Agent");
        ShortUrl shortUrl = service.registerAccessAndGet(shortCode, ip, userAgent == null ? "unknown" : userAgent);
        RedirectView redirectView = new RedirectView(shortUrl.getOriginalUrl());
        redirectView.setStatusCode(org.springframework.http.HttpStatus.FOUND);
        return redirectView;
    }

    private ShortUrlResponse toResponse(ShortUrl shortUrl) {
        return new ShortUrlResponse(service.buildShortUrl(shortUrl.getShortCode()), shortUrl.getOriginalUrl(), shortUrl.getClickCount());
    }

    private record MessageResponse(String message) {
    }
}
