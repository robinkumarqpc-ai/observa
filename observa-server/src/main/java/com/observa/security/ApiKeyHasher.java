package com.observa.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

/**
 * Hashes a complete raw API key (including its prefix) with SHA-256, as 64 lowercase hex characters.
 */
@Component
public class ApiKeyHasher {

    public String hash(String rawApiKey) {
        try {
            // MessageDigest is stateful and not thread-safe, so a new instance is created per call.
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawApiKey.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // Every Java platform is required to support SHA-256.
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
