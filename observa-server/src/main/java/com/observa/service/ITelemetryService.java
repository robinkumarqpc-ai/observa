package com.observa.service;

import com.observa.dto.RequestTelemetryDto;

public interface ITelemetryService {

    void ingestTelemetry(Long environmentId, RequestTelemetryDto dto);
}
