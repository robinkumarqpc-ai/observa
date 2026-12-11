package com.observa.service;

import com.observa.dto.RequestTelemetryDto;
import com.observa.model.ApplicationEnvironment;
import com.observa.model.RequestTelemetry;
import com.observa.repository.ApplicationEnvironmentRepository;
import com.observa.repository.RequestTelemetryRepository;
import org.springframework.stereotype.Service;

@Service
public class TelemetryService implements ITelemetryService {

    private final RequestTelemetryRepository repository;
    private final ApplicationEnvironmentRepository environmentRepository;

    public TelemetryService(RequestTelemetryRepository repository,
                            ApplicationEnvironmentRepository environmentRepository) {
        this.repository = repository;
        this.environmentRepository = environmentRepository;
    }

    @Override
    public void ingestTelemetry(Long environmentId, RequestTelemetryDto dto) {
        // The ID comes from an authenticated API key's existing foreign key, so a reference
        // (no extra SELECT) is enough to set environment_id.
        ApplicationEnvironment environment = environmentRepository.getReferenceById(environmentId);

        RequestTelemetry entity = new RequestTelemetry(
                environment,
                dto.method(),
                dto.uri(),
                dto.status(),
                dto.durationMs(),
                dto.observedAt());
        repository.save(entity);
    }
}
