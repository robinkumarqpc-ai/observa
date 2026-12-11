package com.observa.repository;

import java.util.Optional;

import com.observa.model.ApplicationApiKey;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationApiKeyRepository extends JpaRepository<ApplicationApiKey, Long> {

    /**
     * Finds an active (non-revoked) key by its hash. The environment is fetched in the same query so its
     * application ID can be read outside a persistence context (authentication runs in a servlet filter).
     */
    @EntityGraph(attributePaths = "environment")
    Optional<ApplicationApiKey> findByKeyHashAndRevokedAtIsNull(String keyHash);

    Optional<ApplicationApiKey> findByIdAndEnvironment_Id(Long id, Long environmentId);
}
