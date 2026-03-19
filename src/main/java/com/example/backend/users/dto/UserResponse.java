package com.example.backend.users.dto;

// DTO de salida: define la forma del objeto devuelto al cliente.
// Evita exponer campos internos (contraseñas, tokens, etc.)

import java.time.LocalDateTime;

public class UserResponse {
    private Long          id;
    private String        name;
    private String        email;
    private boolean       isActive;
    private LocalDateTime createdAt;

    // Constructor de mapeo desde entidad
    public UserResponse(Long id, String name, String email,
                        boolean isActive, LocalDateTime createdAt) {
        this.id        = id;
        this.name      = name;
        this.email     = email;
        this.isActive  = isActive;
        this.createdAt = createdAt;
    }

    public Long getId()                { return id; }
    public String getName()            { return name; }
    public String getEmail()           { return email; }
    public boolean isActive()          { return isActive; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
}