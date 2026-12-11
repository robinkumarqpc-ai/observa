package com.observa.service;

import com.observa.dto.ApplicationEnvironmentRegistrationRequest;
import com.observa.dto.ApplicationEnvironmentResponseDto;
import com.observa.exception.ApplicationNotFoundException;
import com.observa.exception.EnvironmentAlreadyExistsException;
import com.observa.model.Application;
import com.observa.model.ApplicationEnvironment;
import com.observa.repository.ApplicationEnvironmentRepository;
import com.observa.repository.ApplicationRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class ApplicationEnvironmentService implements IApplicationEnvironmentService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationEnvironmentRepository environmentRepository;

    public ApplicationEnvironmentService(ApplicationRepository applicationRepository,
                                         ApplicationEnvironmentRepository environmentRepository) {
        this.applicationRepository = applicationRepository;
        this.environmentRepository = environmentRepository;
    }

    @Override
    public ApplicationEnvironmentResponseDto registerEnvironment(Long applicationId,
                                                                 ApplicationEnvironmentRegistrationRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException(applicationId));

        String name = request.name().trim();

        if (environmentRepository.existsByApplicationIdAndName(applicationId, name)) {
            throw new EnvironmentAlreadyExistsException(applicationId, name);
        }

        ApplicationEnvironment saved;
        try {
            saved = environmentRepository.save(new ApplicationEnvironment(application, name));
        } catch (DataIntegrityViolationException ex) {
            // A concurrent request registered the same name between the check and the insert.
            if (violates(ex, ApplicationEnvironment.UK_APPLICATION_ID_NAME)) {
                throw new EnvironmentAlreadyExistsException(applicationId, name, ex);
            }
            throw ex;
        }

        return toResponse(saved);
    }

    private boolean violates(DataIntegrityViolationException ex, String constraintName) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                return constraintName.equalsIgnoreCase(violation.getConstraintName());
            }
        }
        return false;
    }

    private ApplicationEnvironmentResponseDto toResponse(ApplicationEnvironment environment) {
        return new ApplicationEnvironmentResponseDto(
                environment.getId(),
                environment.getApplication().getId(),
                environment.getName(),
                environment.getCreatedAt());
    }
}
