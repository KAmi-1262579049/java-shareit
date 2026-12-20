
package ru.practicum.shareit.booking;

import java.util.List;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

// Интерфейс для выполнения операций с бронированиями
public interface BookingService {

    // Создаёт новое бронирование от имени пользователя
    BookingDto create(long userId, BookingRequestDto dto);

    // Подтверждает или отклоняет бронирование владельцем вещи
    BookingDto approve(long userId, long id, boolean approved);

    // Возвращает информацию о бронировании по идентификатору
    BookingDto get(long userId, long id);

    // Возвращает список бронирований с учётом статуса и роли пользователя
    List<BookingDto> list(long userId, String state, boolean owner);
}
