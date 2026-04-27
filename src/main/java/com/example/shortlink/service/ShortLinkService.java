package com.example.shortlink.service;

import com.example.shortlink.dto.CreateShortLinkRequest;
import com.example.shortlink.dto.ShortLinkResponse;
import com.example.shortlink.entity.ShortLink;
import com.example.shortlink.exception.ShortCodeAlreadyExistsException;
import com.example.shortlink.exception.ShortLinkExpiredException;
import com.example.shortlink.exception.ShortLinkNotFoundException;
import com.example.shortlink.repository.ShortLinkRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.regex.Pattern;

@Service
public class ShortLinkService {
    private final ShortLinkRepository repository;
    private final Random random = new Random();

    private static final String SHORTCODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final Pattern URL_PATTERN = Pattern.compile("^https?://.*");

    @Value("${shortlink.default-expiry-days:30}")
    private int defaultExpiryDays;

    @Value("${shortlink.shortcode-length:6}")
    private int shortCodeLength;

    public ShortLinkService(ShortLinkRepository repository) {
        this.repository = repository;
    }

    public ShortLinkResponse createShortLink(CreateShortLinkRequest request) {
        String shortCode;

        if (request.getShortCode() != null && !request.getShortCode().trim().isEmpty()) {
            shortCode = request.getShortCode().trim();
            if (repository.existsByShortCode(shortCode)) {
                throw new ShortCodeAlreadyExistsException(shortCode);
            }
        } else {
            shortCode = generateUniqueShortCode();
        }

        LocalDateTime now = LocalDateTime.now();
        int expiryDays = request.getExpiryDays() != null ? request.getExpiryDays() : defaultExpiryDays;
        LocalDateTime expiresAt = now.plusDays(expiryDays);

        ShortLink shortLink = ShortLink.builder()
                .shortCode(shortCode)
                .originalUrl(request.getUrl())
                .createdAt(now)
                .expiresAt(expiresAt)
                .visitCount(0)
                .build();

        repository.save(shortLink);

        return toResponse(shortLink);
    }

    public ShortLinkResponse getShortLinkInfo(String shortCode) {
        ShortLink shortLink = findShortLink(shortCode);
        return toResponse(shortLink);
    }

    public String getOriginalUrlAndIncrementVisit(String shortCode) {
        ShortLink shortLink = findShortLink(shortCode);

        if (shortLink.isExpired()) {
            throw new ShortLinkExpiredException(shortCode);
        }

        shortLink.incrementVisitCount();
        repository.save(shortLink);

        return shortLink.getOriginalUrl();
    }

    private ShortLink findShortLink(String shortCode) {
        return repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortLinkNotFoundException(shortCode));
    }

    private String generateUniqueShortCode() {
        String shortCode;
        int attempts = 0;
        int maxAttempts = 100;

        do {
            shortCode = generateRandomShortCode();
            attempts++;
        } while (repository.existsByShortCode(shortCode) && attempts < maxAttempts);

        if (attempts >= maxAttempts) {
            throw new RuntimeException("Failed to generate unique short code after " + maxAttempts + " attempts");
        }

        return shortCode;
    }

    private String generateRandomShortCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < shortCodeLength; i++) {
            int index = random.nextInt(SHORTCODE_CHARS.length());
            sb.append(SHORTCODE_CHARS.charAt(index));
        }
        return sb.toString();
    }

    private ShortLinkResponse toResponse(ShortLink shortLink) {
        return ShortLinkResponse.builder()
                .shortCode(shortLink.getShortCode())
                .originalUrl(shortLink.getOriginalUrl())
                .shortUrl("http://localhost:8080/" + shortLink.getShortCode())
                .createdAt(shortLink.getCreatedAt())
                .expiresAt(shortLink.getExpiresAt())
                .visitCount(shortLink.getVisitCount())
                .expired(shortLink.isExpired())
                .build();
    }
}
