package com.example.shortlink.exception;

public class ShortLinkNotFoundException extends RuntimeException {
    public ShortLinkNotFoundException(String shortCode) {
        super("Short link not found for code: " + shortCode);
    }
}
