package ru.practicum.shareit.booking;

import java.util.List;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

// Операции бронирования
public interface BookingService {
    BookingDto create(long userId, BookingRequestDto dto);
    BookingDto approve(long userId, long id, boolean approved);
    BookingDto get(long userId, long id);
    List<BookingDto> list(long userId, String state, boolean owner);
}
