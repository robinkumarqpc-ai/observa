package com.observa.service;

import com.observa.dto.ApplicationRegistrationRequest;
import com.observa.dto.ApplicationResponseDto;

public interface IApplicationService {

    ApplicationResponseDto registerApplication(ApplicationRegistrationRequest request);
}
