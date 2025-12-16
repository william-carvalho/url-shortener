package com.example.urlshortener;

import com.example.urlshortener.application.ShortUrlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ShortUrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShortUrlService service;

    @Test
    @DisplayName("POST /api/shorten should create short url")
    void createShorten() throws Exception {
        mockMvc.perform(post("/api/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("url", "https://example.com"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.short_url").isNotEmpty())
                .andExpect(jsonPath("$.original_url", is("https://example.com")))
                .andExpect(jsonPath("$.clicks", is(0)));
    }

    @Test
    @DisplayName("GET /api/links should list created links")
    void listLinks() throws Exception {
        service.createShortUrl("https://example.com/a");
        service.createShortUrl("https://example.com/b");

        mockMvc.perform(get("/api/links"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("GET /{shortCode} should redirect to original url")
    void redirect() throws Exception {
        var shortUrl = service.createShortUrl("https://redirect.to/here");

        mockMvc.perform(get("/" + shortUrl.getShortCode()))
                .andExpect(status().isFound())
                .andExpect(header().exists("Location"))
                .andExpect(redirectedUrl("https://redirect.to/here"));
    }

    @Test
    @DisplayName("DELETE /api/links/{shortCode} should remove link")
    void deleteLink() throws Exception {
        var shortUrl = service.createShortUrl("https://example.com/delete");

        mockMvc.perform(delete("/api/links/" + shortUrl.getShortCode()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Link deleted successfully")));
    }
}
