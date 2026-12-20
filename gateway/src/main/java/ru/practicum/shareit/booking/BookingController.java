package ru.practicum.shareit.booking;

import java.util.Map;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Positive;
import ru.practicum.shareit.client.BaseClient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

// REST API бронирований
@Validated
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BaseClient service;

    @PostMapping
    public ResponseEntity<byte[]> create(@RequestHeader("X-Sharer-User-Id") @Positive long userId,
                             @Valid @RequestBody BookingRequestDto dto) {
        if (!dto.getEnd().isAfter(dto.getStart())) {
            throw new IllegalArgumentException("Invalid booking dates");
        }
        return service.send(HttpMethod.POST, "/bookings", userId, dto, Map.of());
    }

    @PatchMapping("/{bookingId}")
    public ResponseEntity<byte[]> approve(@RequestHeader("X-Sharer-User-Id") @Positive long userId,
                              @PathVariable @Positive long bookingId, @RequestParam boolean approved) {
        return service.send(HttpMethod.PATCH, "/bookings/" + bookingId, userId, null, Map.of("approved", approved));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<byte[]> get(@RequestHeader("X-Sharer-User-Id") @Positive long userId,
                                     @PathVariable @Positive long bookingId) {
        return service.send(HttpMethod.GET, "/bookings/" + bookingId, userId, null, Map.of());
    }

    @GetMapping
    public ResponseEntity<byte[]> list(@RequestHeader("X-Sharer-User-Id") @Positive long userId,
                                 @RequestParam(defaultValue = "ALL") String state) {
        validateState(state);
        return service.send(HttpMethod.GET, "/bookings", userId, null, Map.of("state", state));
    }

    @GetMapping("/owner")
    public ResponseEntity<byte[]> owner(@RequestHeader("X-Sharer-User-Id") @Positive long userId,
                                  @RequestParam(defaultValue = "ALL") String state) {
        validateState(state);
        return service.send(HttpMethod.GET, "/bookings/owner", userId, null, Map.of("state", state));
    }

    // Проверяет допустимое состояние бронирования до отправки запроса
    private void validateState(String state) {
        if (!java.util.Set.of("ALL", "CURRENT", "PAST", "FUTURE", "WAITING", "REJECTED").contains(state)) {
            throw new IllegalArgumentException("Unknown state: " + state);
        }
    }
}
