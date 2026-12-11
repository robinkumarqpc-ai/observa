package com.observa.service;

import com.observa.dto.ApplicationApiKeyResponseDto;
import com.observa.dto.ApplicationApiKeyRevocationResponseDto;

public interface IApplicationApiKeyService {

    ApplicationApiKeyResponseDto generateApiKey(Long applicationId, Long environmentId);

    ApplicationApiKeyRevocationResponseDto revokeApiKey(Long applicationId, Long environmentId, Long apiKeyId);
}
