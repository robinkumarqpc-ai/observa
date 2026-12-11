package com.observa.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Table(
        name = "application_api_keys",
        uniqueConstraints = @UniqueConstraint(name = "uk_application_api_keys_key_hash", columnNames = "key_hash"),
        indexes = @Index(name = "idx_application_api_keys_environment_id", columnList = "environment_id"))
@Getter
public class ApplicationApiKey extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "environment_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_application_api_keys_environment"))
    private ApplicationEnvironment environment;

    @Column(name = "key_hash", nullable = false, length = 255)
    private String keyHash;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected ApplicationApiKey() {
        // Required by JPA
    }

    public ApplicationApiKey(ApplicationEnvironment environment, String keyHash) {
        this.environment = environment;
        this.keyHash = keyHash;
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    /**
     * Revokes the key. Idempotent: an already revoked key keeps its original revocation time.
     */
    public void revoke(Instant revokedAt) {
        if (this.revokedAt == null) {
            this.revokedAt = revokedAt;
        }
    }
}
