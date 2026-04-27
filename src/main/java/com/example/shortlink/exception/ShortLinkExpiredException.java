package com.example.shortlink.exception;

public class ShortLinkExpiredException extends RuntimeException {
    public ShortLinkExpiredException(String shortCode) {
        super("Short link has expired: " + shortCode);
    }
}
