package com.observa.controller;

import com.observa.dto.ApplicationEnvironmentRegistrationRequest;
import com.observa.dto.ApplicationEnvironmentResponseDto;
import com.observa.service.IApplicationEnvironmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/applications/{applicationId}/environments")
public class ApplicationEnvironmentController {

    private final IApplicationEnvironmentService environmentService;

    public ApplicationEnvironmentController(IApplicationEnvironmentService environmentService) {
        this.environmentService = environmentService;
    }

    @PostMapping
    public ResponseEntity<ApplicationEnvironmentResponseDto> registerEnvironment(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationEnvironmentRegistrationRequest request) {
        ApplicationEnvironmentResponseDto response = environmentService.registerEnvironment(applicationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
