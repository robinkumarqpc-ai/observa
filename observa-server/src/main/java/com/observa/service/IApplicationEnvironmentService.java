package com.observa.service;

import com.observa.dto.ApplicationEnvironmentRegistrationRequest;
import com.observa.dto.ApplicationEnvironmentResponseDto;

public interface IApplicationEnvironmentService {

    ApplicationEnvironmentResponseDto registerEnvironment(Long applicationId,
                                                          ApplicationEnvironmentRegistrationRequest request);
}
