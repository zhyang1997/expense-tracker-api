package com.example.shortlink.controller;

import com.example.shortlink.dto.CreateShortLinkRequest;
import com.example.shortlink.dto.ShortLinkResponse;
import com.example.shortlink.service.ShortLinkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shortlinks")
public class ShortLinkApiController {
    private final ShortLinkService shortLinkService;

    public ShortLinkApiController(ShortLinkService shortLinkService) {
        this.shortLinkService = shortLinkService;
    }

    @PostMapping
    public ResponseEntity<ShortLinkResponse> createShortLink(@Valid @RequestBody CreateShortLinkRequest request) {
        ShortLinkResponse response = shortLinkService.createShortLink(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<ShortLinkResponse> getShortLinkInfo(@PathVariable String shortCode) {
        ShortLinkResponse response = shortLinkService.getShortLinkInfo(shortCode);
        return ResponseEntity.ok(response);
    }
}
