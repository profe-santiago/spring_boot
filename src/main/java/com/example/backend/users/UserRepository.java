package com.example.backend.users;

// Repositorio: Spring Data JPA genera la implementación automáticamente.
// Solo se declaran los métodos necesarios — Spring los implementa en runtime.

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}