package ru.practicum.shareit.booking;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

// REST API бронирований
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService service;

    @PostMapping
    public BookingDto create(@RequestHeader("X-Sharer-User-Id") long userId,
                             @Valid @RequestBody BookingRequestDto dto) {
        return service.create(userId, dto);
    }

    @PatchMapping("/{bookingId}")
    public BookingDto approve(@RequestHeader("X-Sharer-User-Id") long userId,
                              @PathVariable long bookingId, @RequestParam boolean approved) {
        return service.approve(userId, bookingId, approved);
    }

    @GetMapping("/{bookingId}")
    public BookingDto get(@RequestHeader("X-Sharer-User-Id") long userId, @PathVariable long bookingId) {
        return service.get(userId, bookingId);
    }

    @GetMapping
    public List<BookingDto> list(@RequestHeader("X-Sharer-User-Id") long userId,
                                 @RequestParam(defaultValue = "ALL") String state) {
        return service.list(userId, state, false);
    }

    @GetMapping("/owner")
    public List<BookingDto> owner(@RequestHeader("X-Sharer-User-Id") long userId,
                                  @RequestParam(defaultValue = "ALL") String state) {
        return service.list(userId, state, true);
    }
}
