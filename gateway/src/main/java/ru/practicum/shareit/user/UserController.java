package ru.practicum.shareit.user;

import java.util.Map;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Positive;
import ru.practicum.shareit.client.BaseClient;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

// Контроллер для обработки HTTP-запросов пользователей
@Validated
@RestController
@RequestMapping("/users")
public class UserController {

    // Сервис для выполнения операций с пользователями
    private final BaseClient service;

    // Конструктор для внедрения сервиса пользователей
    public UserController(BaseClient service) {
        this.service = service;
    }

    // Создаёт нового пользователя на основе переданных данных
    @PostMapping
    public ResponseEntity<byte[]> create(@Valid @RequestBody UserDto dto) {
        return service.send(HttpMethod.POST, "/users", null, dto, Map.of());
    }

    // Обновляет данные пользователя по его идентификатору
    @PatchMapping("/{id}")
    public ResponseEntity<byte[]> patch(@PathVariable @Positive long id, @RequestBody UserDto dto) {
        if (dto.getName() != null && dto.getName().isBlank()) {
            throw new IllegalArgumentException("Invalid name");
        }
        if (dto.getEmail() != null && !dto.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Invalid email");
        }
        return service.send(HttpMethod.PATCH, "/users/" + id, null, dto, Map.of());
    }

    // Возвращает пользователя по его идентификатору
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> get(@PathVariable @Positive long id) {
        return service.send(HttpMethod.GET, "/users/" + id, null, null, Map.of());
    }

    // Возвращает список всех пользователей
    @GetMapping
    public ResponseEntity<byte[]> all() {
        return service.send(HttpMethod.GET, "/users", null, null, Map.of());
    }

    // Удаляет пользователя по его идентификатору
    @DeleteMapping("/{id}")
    public ResponseEntity<byte[]> delete(@PathVariable @Positive long id) {
        return service.send(HttpMethod.DELETE, "/users/" + id, null, null, Map.of());
    }
}
