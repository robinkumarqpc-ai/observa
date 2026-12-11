package com.observa.controller;

import com.observa.dto.ApplicationApiKeyResponseDto;
import com.observa.dto.ApplicationApiKeyRevocationResponseDto;
import com.observa.service.IApplicationApiKeyService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/applications/{applicationId}/environments/{environmentId}/api-keys")
public class ApplicationApiKeyController {

    private final IApplicationApiKeyService apiKeyService;

    public ApplicationApiKeyController(IApplicationApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @PostMapping
    public ResponseEntity<ApplicationApiKeyResponseDto> generateApiKey(@PathVariable Long applicationId,
                                                                       @PathVariable Long environmentId) {
        ApplicationApiKeyResponseDto response = apiKeyService.generateApiKey(applicationId, environmentId);
        // The body contains a secret credential; it must not be stored by browsers or proxies.
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(response);
    }

    @PostMapping("/{apiKeyId}/revoke")
    public ApplicationApiKeyRevocationResponseDto revokeApiKey(@PathVariable Long applicationId,
                                                               @PathVariable Long environmentId,
                                                               @PathVariable Long apiKeyId) {
        return apiKeyService.revokeApiKey(applicationId, environmentId, apiKeyId);
    }
}
