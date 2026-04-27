package com.example.shortlink.controller;

import com.example.shortlink.dto.CreateShortLinkRequest;
import com.example.shortlink.dto.ShortLinkResponse;
import com.example.shortlink.service.ShortLinkService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ShortLinkApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShortLinkService shortLinkService;

    @Test
    void createShortLink_WithValidUrl_ShouldReturnCreated() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode", notNullValue()))
                .andExpect(jsonPath("$.originalUrl").value("https://example.com"))
                .andExpect(jsonPath("$.shortUrl", notNullValue()));
    }

    @Test
    void createShortLink_WithCustomShortCode_ShouldReturnCreated() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("customcode")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").value("customcode"));
    }

    @Test
    void createShortLink_WithInvalidUrl_ShouldReturnBadRequest() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("ftp://example.com")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createShortLink_WithBlankUrl_ShouldReturnBadRequest() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createShortLink_WithDuplicateCustomCode_ShouldReturnConflict() throws Exception {
        CreateShortLinkRequest request1 = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("duplicate")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        CreateShortLinkRequest request2 = CreateShortLinkRequest.builder()
                .url("https://another.com")
                .shortCode("duplicate")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict());
    }

    @Test
    void getShortLinkInfo_WithExistingCode_ShouldReturnOk() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("testinfo")
                .build();
        shortLinkService.createShortLink(request);

        mockMvc.perform(get("/api/shortlinks/testinfo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value("testinfo"))
                .andExpect(jsonPath("$.originalUrl").value("https://example.com"));
    }

    @Test
    void getShortLinkInfo_WithNonExistingCode_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/shortlinks/nonexistent"))
                .andExpect(status().isNotFound());
    }

    @Test
    void redirectToOriginalUrl_WithExistingCode_ShouldRedirect() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("redirecttest")
                .build();
        shortLinkService.createShortLink(request);

        mockMvc.perform(get("/redirecttest"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com"));
    }

    @Test
    void redirectToOriginalUrl_WithNonExistingCode_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/nonexistentcode"))
                .andExpect(status().isNotFound());
    }
}
