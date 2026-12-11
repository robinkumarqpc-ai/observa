package com.observa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Table(
        name = "application_environments",
        uniqueConstraints = @UniqueConstraint(
                name = ApplicationEnvironment.UK_APPLICATION_ID_NAME,
                columnNames = {"application_id", "name"}))
@Getter
public class ApplicationEnvironment extends BaseEntity {

    public static final String UK_APPLICATION_ID_NAME = "uk_application_environments_application_id_name";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "application_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_application_environments_application"))
    private Application application;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    protected ApplicationEnvironment() {
        // Required by JPA
    }

    public ApplicationEnvironment(Application application, String name) {
        this.application = application;
        this.name = name;
    }
}
