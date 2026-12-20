package ru.practicum.shareit.request;

import java.util.Map;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import ru.practicum.shareit.client.BaseClient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.request.dto.ItemRequestDto;

// REST API запросов вещей
@Validated
@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
public class ItemRequestController {
    private final BaseClient service;

    @PostMapping
    public ResponseEntity<byte[]> create(@RequestHeader("X-Sharer-User-Id") @Positive long userId,
                                 @Valid @RequestBody ItemRequestDto dto) {
        return service.send(HttpMethod.POST, "/requests", userId, dto, Map.of());
    }

    @GetMapping
    public ResponseEntity<byte[]> own(@RequestHeader("X-Sharer-User-Id") @Positive long userId) {
        return service.send(HttpMethod.GET, "/requests", userId, null, Map.of());
    }

    @GetMapping("/all")
    public ResponseEntity<byte[]> all(@RequestHeader("X-Sharer-User-Id") @Positive long userId,
                                    @RequestParam(defaultValue = "0") @PositiveOrZero int from,
                                    @RequestParam(defaultValue = "2147483647") @Positive int size) {
        return service.send(HttpMethod.GET, "/requests/all", userId, null, Map.of("from", from, "size", size));
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<byte[]> get(@RequestHeader("X-Sharer-User-Id") @Positive long userId,
                                     @PathVariable @Positive long requestId) {
        return service.send(HttpMethod.GET, "/requests/" + requestId, userId, null, Map.of());
    }
}
