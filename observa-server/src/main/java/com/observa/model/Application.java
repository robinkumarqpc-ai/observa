package com.observa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "applications")
@Getter
public class Application extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    protected Application() {
        // Required by JPA
    }

    public Application(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
