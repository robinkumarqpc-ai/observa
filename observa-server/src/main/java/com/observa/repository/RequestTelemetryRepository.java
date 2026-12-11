package com.observa.repository;

import com.observa.model.RequestTelemetry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestTelemetryRepository extends JpaRepository<RequestTelemetry, Long> {
}
