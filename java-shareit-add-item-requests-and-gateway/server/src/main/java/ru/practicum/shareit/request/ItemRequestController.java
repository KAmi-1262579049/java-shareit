package ru.practicum.shareit.request;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.request.dto.ItemRequestDto;

// REST API запросов вещей
@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
public class ItemRequestController {
    private final ItemRequestService service;

    @PostMapping
    public ItemRequestDto create(@RequestHeader("X-Sharer-User-Id") long userId,
                                 @Valid @RequestBody ItemRequestDto dto) {
        return service.create(userId, dto);
    }

    @GetMapping
    public List<ItemRequestDto> own(@RequestHeader("X-Sharer-User-Id") long userId) {
        return service.own(userId);
    }

    @GetMapping("/all")
    public List<ItemRequestDto> all(@RequestHeader("X-Sharer-User-Id") long userId,
                                    @RequestParam(defaultValue = "0") int from,
                                    @RequestParam(defaultValue = "2147483647") int size) {
        return service.all(userId, from, size);
    }

    @GetMapping("/{requestId}")
    public ItemRequestDto get(@RequestHeader("X-Sharer-User-Id") long userId, @PathVariable long requestId) {
        return service.get(userId, requestId);
    }
}
