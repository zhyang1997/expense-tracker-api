package com.example.shortlink.repository;

import com.example.shortlink.entity.ShortLink;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ShortLinkRepository {
    private final Map<String, ShortLink> shortLinks = new ConcurrentHashMap<>();

    public ShortLink save(ShortLink shortLink) {
        shortLinks.put(shortLink.getShortCode(), shortLink);
        return shortLink;
    }

    public Optional<ShortLink> findByShortCode(String shortCode) {
        return Optional.ofNullable(shortLinks.get(shortCode));
    }

    public boolean existsByShortCode(String shortCode) {
        return shortLinks.containsKey(shortCode);
    }

    public void deleteByShortCode(String shortCode) {
        shortLinks.remove(shortCode);
    }

    public long count() {
        return shortLinks.size();
    }

    public void clear() {
        shortLinks.clear();
    }
}
