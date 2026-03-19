package com.example.backend.users.dto;

// DTO de entrada: valida el body del request al crear un usuario.
// Bean Validation actúa cuando el controller usa @Valid.

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUserRequest {

    @NotBlank(message = "El nombre es requerido")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String name;

    @NotBlank(message = "El email es requerido")
    @Email(message = "Formato de email inválido")
    private String email;

    public CreateUserRequest() {}

    public String getName()        { return name; }
    public void setName(String n)  { this.name = n; }
    public String getEmail()       { return email; }
    public void setEmail(String e) { this.email = e; }
}