package com.example.backend.users;

// Entidad JPA: define el esquema de la tabla 'users' en PostgreSQL.
// Los decoradores @Entity, @Column, etc. son leídos por Hibernate en runtime.

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 255, nullable = false, unique = true)
    private String email;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructores
    public User() {}

    public User(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    // Getters y setters
    public Long getId()                    { return id; }
    public String getName()                { return name; }
    public void setName(String name)       { this.name = name; }
    public String getEmail()               { return email; }
    public void setEmail(String email)     { this.email = email; }
    public boolean isActive()              { return isActive; }
    public void setActive(boolean active)  { isActive = active; }
    public LocalDateTime getCreatedAt()    { return createdAt; }
}