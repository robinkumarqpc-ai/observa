package com.observa.config;

import java.security.SecureRandom;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiKeyCryptoConfiguration {

    /**
     * One shared, thread-safe SecureRandom (singleton scope) for all cryptographic random generation.
     */
    @Bean
    public SecureRandom secureRandom() {
        return new SecureRandom();
    }
}
