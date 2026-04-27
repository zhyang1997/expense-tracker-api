package com.example.shortlink.exception;

public class InvalidUrlException extends RuntimeException {
    public InvalidUrlException(String url) {
        super("Invalid URL: " + url + ". URL must start with http:// or https://");
    }
}
