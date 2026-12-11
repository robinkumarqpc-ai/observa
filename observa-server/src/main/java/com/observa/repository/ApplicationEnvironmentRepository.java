package com.observa.repository;

import java.util.Optional;

import com.observa.model.ApplicationEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationEnvironmentRepository extends JpaRepository<ApplicationEnvironment, Long> {

    boolean existsByApplicationIdAndName(Long applicationId, String name);

    Optional<ApplicationEnvironment> findByIdAndApplication_Id(Long id, Long applicationId);
}
