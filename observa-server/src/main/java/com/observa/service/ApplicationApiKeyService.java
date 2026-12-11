package com.observa.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.observa.dto.ApplicationApiKeyResponseDto;
import com.observa.dto.ApplicationApiKeyRevocationResponseDto;
import com.observa.exception.ApiKeyNotFoundException;
import com.observa.exception.ApplicationEnvironmentNotFoundException;
import com.observa.exception.ApplicationNotFoundException;
import com.observa.model.ApplicationApiKey;
import com.observa.model.ApplicationEnvironment;
import com.observa.repository.ApplicationApiKeyRepository;
import com.observa.repository.ApplicationEnvironmentRepository;
import com.observa.repository.ApplicationRepository;
import com.observa.security.ApiKeyGenerator;
import com.observa.security.ApiKeyHasher;
import org.springframework.stereotype.Service;

@Service
public class ApplicationApiKeyService implements IApplicationApiKeyService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationEnvironmentRepository environmentRepository;
    private final ApplicationApiKeyRepository apiKeyRepository;
    private final ApiKeyGenerator apiKeyGenerator;
    private final ApiKeyHasher apiKeyHasher;

    public ApplicationApiKeyService(ApplicationRepository applicationRepository,
                                    ApplicationEnvironmentRepository environmentRepository,
                                    ApplicationApiKeyRepository apiKeyRepository,
                                    ApiKeyGenerator apiKeyGenerator,
                                    ApiKeyHasher apiKeyHasher) {
        this.applicationRepository = applicationRepository;
        this.environmentRepository = environmentRepository;
        this.apiKeyRepository = apiKeyRepository;
        this.apiKeyGenerator = apiKeyGenerator;
        this.apiKeyHasher = apiKeyHasher;
    }

    @Override
    public ApplicationApiKeyResponseDto generateApiKey(Long applicationId, Long environmentId) {
        ApplicationEnvironment environment = resolveEnvironment(applicationId, environmentId);

        String rawKey = apiKeyGenerator.generate();
        ApplicationApiKey saved = apiKeyRepository.save(new ApplicationApiKey(environment, apiKeyHasher.hash(rawKey)));

        // The raw key is returned to the caller once and is never persisted or logged.
        return new ApplicationApiKeyResponseDto(
                saved.getId(),
                saved.getEnvironment().getId(),
                rawKey,
                saved.getCreatedAt());
    }

    @Override
    public ApplicationApiKeyRevocationResponseDto revokeApiKey(Long applicationId, Long environmentId, Long apiKeyId) {
        ApplicationEnvironment environment = resolveEnvironment(applicationId, environmentId);

        ApplicationApiKey apiKey = apiKeyRepository.findByIdAndEnvironment_Id(apiKeyId, environment.getId())
                .orElseThrow(() -> new ApiKeyNotFoundException(environmentId, apiKeyId));

        // Idempotent: revoking an already revoked key keeps the original revocation time.
        // Truncated to PostgreSQL's microsecond precision so the response matches what is stored.
        apiKey.revoke(Instant.now().truncatedTo(ChronoUnit.MICROS));
        ApplicationApiKey saved = apiKeyRepository.save(apiKey);

        // API-key authentication only accepts keys with revoked_at IS NULL, so this takes effect
        // for the very next telemetry request.
        return new ApplicationApiKeyRevocationResponseDto(
                saved.getId(),
                environment.getId(),
                saved.getCreatedAt(),
                saved.getRevokedAt());
    }

    private ApplicationEnvironment resolveEnvironment(Long applicationId, Long environmentId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApplicationNotFoundException(applicationId);
        }
        return environmentRepository.findByIdAndApplication_Id(environmentId, applicationId)
                .orElseThrow(() -> new ApplicationEnvironmentNotFoundException(applicationId, environmentId));
    }
}
