package com.observa.security;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

/**
 * Generates raw API-key secrets: {@code obs_} + URL-safe Base64 (no padding) of 32 random bytes.
 */
@Component
public class ApiKeyGenerator {

    private static final String KEY_PREFIX = "obs_";
    private static final int KEY_BYTES = 32; // 256 bits of entropy

    // Immutable and thread-safe JDK object.
    private static final Base64.Encoder BASE64_URL = Base64.getUrlEncoder().withoutPadding();

    private final SecureRandom secureRandom;

    public ApiKeyGenerator(SecureRandom secureRandom) {
        this.secureRandom = secureRandom;
    }

    public String generate() {
        byte[] randomBytes = new byte[KEY_BYTES];


        secureRandom.nextBytes(randomBytes);
        return KEY_PREFIX + BASE64_URL.encodeToString(randomBytes);
    }
}
