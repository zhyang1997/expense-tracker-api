package com.example.shortlink.controller;

import com.example.shortlink.dto.CreateShortLinkRequest;
import com.example.shortlink.service.ShortLinkService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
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
                .andExpect(jsonPath("$.shortUrl", notNullValue()))
                .andExpect(jsonPath("$.expired").value(false));
    }

    @Test
    void createShortLink_WithHttpUrl_ShouldReturnCreated() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("http://example.com")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.originalUrl").value("http://example.com"));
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
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("URL")))
                .andExpect(jsonPath("$.path").value("/api/shortlinks"));
    }

    @Test
    void createShortLink_WithBlankUrl_ShouldReturnBadRequest() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/shortlinks"));
    }

    @Test
    void createShortLink_WithNullUrl_ShouldReturnBadRequest() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url(null)
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createShortLink_WithNonHttpUrl_ShouldReturnBadRequest() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("javascript:alert('test')")
                .build();

        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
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
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("already exists")))
                .andExpect(jsonPath("$.path").value("/api/shortlinks"));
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
                .andExpect(jsonPath("$.originalUrl").value("https://example.com"))
                .andExpect(jsonPath("$.expired").value(false));
    }

    @Test
    void getShortLinkInfo_WithNonExistingCode_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/shortlinks/nonexistent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", containsString("not found")))
                .andExpect(jsonPath("$.path").value("/api/shortlinks/nonexistent"));
    }

    @Test
    void getShortLinkInfo_WithExpiredLink_ShouldReturnInfoWithExpiredTrue() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("expiredinfoapi")
                .expiryDays(-1)
                .build();
        shortLinkService.createShortLink(request);

        mockMvc.perform(get("/api/shortlinks/expiredinfoapi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value("expiredinfoapi"))
                .andExpect(jsonPath("$.originalUrl").value("https://example.com"))
                .andExpect(jsonPath("$.expired").value(true));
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
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/nonexistentcode"));
    }

    @Test
    void redirectToOriginalUrl_WithExpiredLink_ShouldReturnGone() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("expiredredirect")
                .expiryDays(-1)
                .build();
        shortLinkService.createShortLink(request);

        mockMvc.perform(get("/expiredredirect"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(410))
                .andExpect(jsonPath("$.error").value("Gone"))
                .andExpect(jsonPath("$.message", containsString("expired")))
                .andExpect(jsonPath("$.path").value("/expiredredirect"));
    }

    @Test
    void redirectToOriginalUrl_WithExpiredLink_ShouldNotIncrementVisitCount() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("noincrementredirect")
                .expiryDays(-1)
                .build();
        shortLinkService.createShortLink(request);

        mockMvc.perform(get("/api/shortlinks/noincrementredirect"))
                .andExpect(jsonPath("$.visitCount").value(0));

        mockMvc.perform(get("/noincrementredirect"))
                .andExpect(status().isGone());

        mockMvc.perform(get("/api/shortlinks/noincrementredirect"))
                .andExpect(jsonPath("$.visitCount").value(0));
    }

    @Test
    void redirectToOriginalUrl_ShouldIncrementVisitCount() throws Exception {
        CreateShortLinkRequest request = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("incrementtest")
                .build();
        shortLinkService.createShortLink(request);

        mockMvc.perform(get("/api/shortlinks/incrementtest"))
                .andExpect(jsonPath("$.visitCount").value(0));

        mockMvc.perform(get("/incrementtest"))
                .andExpect(status().isFound());

        mockMvc.perform(get("/api/shortlinks/incrementtest"))
                .andExpect(jsonPath("$.visitCount").value(1));

        mockMvc.perform(get("/incrementtest"))
                .andExpect(status().isFound());

        mockMvc.perform(get("/api/shortlinks/incrementtest"))
                .andExpect(jsonPath("$.visitCount").value(2));
    }

    @Test
    void errorResponseFormat_ShouldBeConsistentAcrossAllErrors() throws Exception {
        mockMvc.perform(get("/api/shortlinks/nonexistent123"))
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").isNumber())
                .andExpect(jsonPath("$.error").isString())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.path").isString());

        CreateShortLinkRequest invalidRequest = CreateShortLinkRequest.builder()
                .url("ftp://example.com")
                .build();
        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").isNumber())
                .andExpect(jsonPath("$.error").isString())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.path").isString());

        CreateShortLinkRequest request1 = CreateShortLinkRequest.builder()
                .url("https://example.com")
                .shortCode("consistenttest")
                .build();
        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        CreateShortLinkRequest request2 = CreateShortLinkRequest.builder()
                .url("https://another.com")
                .shortCode("consistenttest")
                .build();
        mockMvc.perform(post("/api/shortlinks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").isNumber())
                .andExpect(jsonPath("$.error").isString())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.path").isString());
    }
}
