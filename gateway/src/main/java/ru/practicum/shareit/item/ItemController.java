package ru.practicum.shareit.item;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Positive;
import ru.practicum.shareit.client.BaseClient;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;

// Контроллер для обработки HTTP-запросов, связанных с вещами
@Validated
@RestController
@RequestMapping("/items")
public class ItemController {

    // Сервис для выполнения операций с вещами
    private final BaseClient service;

    // Конструктор для внедрения сервиса вещей
    public ItemController(BaseClient service) {
        this.service = service;
    }

    // Создаёт новую вещь от имени указанного пользователя
    @PostMapping
    public ResponseEntity<byte[]> create(
            @RequestHeader("X-Sharer-User-Id") @Positive long userId,
            @Valid @RequestBody ItemDto dto) {
        return service.send(HttpMethod.POST, "/items", userId, dto, Map.of());
    }

    // Обновляет информацию о вещи по её идентификатору
    @PatchMapping("/{itemId}")
    public ResponseEntity<byte[]> patch(
            @RequestHeader("X-Sharer-User-Id") @Positive long userId,
            @PathVariable @Positive long itemId,
            @RequestBody ItemDto dto) {
        if ((dto.getName() != null && dto.getName().isBlank())
                || (dto.getDescription() != null && dto.getDescription().isBlank())) {
            throw new IllegalArgumentException("Invalid item");
        }
        return service.send(HttpMethod.PATCH, "/items/" + itemId, userId, dto, Map.of());
    }

    // Возвращает информацию о вещи по её идентификатору
    @GetMapping("/{itemId}")
    public ResponseEntity<byte[]> get(
            @RequestHeader("X-Sharer-User-Id") @Positive long userId,
            @PathVariable @Positive long itemId) {
        return service.send(HttpMethod.GET, "/items/" + itemId, userId, null, Map.of());
    }

    // Возвращает список всех вещей указанного владельца
    @GetMapping
    public ResponseEntity<byte[]> all(
            @RequestHeader("X-Sharer-User-Id") @Positive long userId) {
        return service.send(HttpMethod.GET, "/items", userId, null, Map.of());
    }

    // Ищет доступные вещи по тексту в названии или описании
    @GetMapping("/search")
    public ResponseEntity<byte[]> search(@RequestParam String text) {
        return service.send(HttpMethod.GET, "/items/search", null, null, Map.of("text", text));
    }

    // Добавляет отзыв арендатора после завершения бронирования
    @PostMapping("/{itemId}/comment")
    public ResponseEntity<byte[]> comment(
            @RequestHeader("X-Sharer-User-Id") @Positive long userId,
            @PathVariable @Positive long itemId,
            @Valid @RequestBody CommentDto dto) {
        return service.send(HttpMethod.POST, "/items/" + itemId + "/comment", userId, dto, Map.of());
    }
}
