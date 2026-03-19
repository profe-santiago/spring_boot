package com.example.backend.users;

// Servicio: lógica de negocio del dominio User.
// @Service lo registra en el contenedor de Spring para inyección.
// Solo conoce el repositorio — nunca toca JPA directamente.

import com.example.backend.users.dto.CreateUserRequest;
import com.example.backend.users.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    // Inyección por constructor — práctica recomendada en Spring Boot 3.x
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private UserResponse toDto(User user) {
        return new UserResponse(
                user.getId(), user.getName(), user.getEmail(),
                user.isActive(), user.getCreatedAt()
        );
    }

    public List<UserResponse> getAll() {
        return userRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return toDto(user);
    }

    public UserResponse create(CreateUserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El email ya está registrado");
        }
        User user = new User(req.getName(), req.getEmail());
        return toDto(userRepository.save(user));
    }

    public UserResponse deactivate(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        user.setActive(false);
        return toDto(userRepository.save(user));
    }
}