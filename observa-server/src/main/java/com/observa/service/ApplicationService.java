package com.observa.service;

import com.observa.dto.ApplicationRegistrationRequest;
import com.observa.dto.ApplicationResponseDto;
import com.observa.model.Application;
import com.observa.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

@Service
public class ApplicationService implements IApplicationService {

    private final ApplicationRepository repository;

    public ApplicationService(ApplicationRepository repository) {
        this.repository = repository;
    }

    @Override
    public ApplicationResponseDto registerApplication(ApplicationRegistrationRequest request) {
        Application application = new Application(request.name(), request.description());
        Application saved = repository.save(application);
        return toResponse(saved);
    }

    private ApplicationResponseDto toResponse(Application application) {
        return new ApplicationResponseDto(
                application.getId(),
                application.getName(),
                application.getDescription(),
                application.getCreatedAt());
    }
}
