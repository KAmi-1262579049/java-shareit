package ru.practicum.shareit.booking;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

// Сервис бронирования вещей
@Service
@Transactional
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookings;
    private final ItemRepository items;
    private final UserRepository users;

    // Создаёт запрос на аренду
    @Override
    public BookingDto create(long userId, BookingRequestDto dto) {
        User user = user(userId);
        Item item = items.findById(dto.getItemId()).orElseThrow(() -> new NotFoundException("Item not found"));
        if (item.getOwner().getId() == userId) {
            throw new NotFoundException("Owner cannot book own item");
        }
        if (!Boolean.TRUE.equals(item.getAvailable()) || dto.getStart() == null || dto.getEnd() == null
                || dto.getStart().isBefore(LocalDateTime.now()) || !dto.getEnd().isAfter(dto.getStart())) {
            throw new IllegalArgumentException("Invalid booking");
        }
        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(user);
        booking.setStart(dto.getStart());
        booking.setEnd(dto.getEnd());
        booking.setStatus(BookingStatus.WAITING);
        return BookingMapper.toDto(bookings.save(booking));
    }

    // Подтверждает или отклоняет запрос
    @Override
    public BookingDto approve(long userId, long id, boolean approved) {
        Booking booking = booking(id);
        if (booking.getItem().getOwner().getId() != userId) {
            throw new ForbiddenException("Only owner can approve booking");
        }
        if (booking.getStatus() != BookingStatus.WAITING) {
            throw new IllegalArgumentException("Booking already processed");
        }
        if (approved && bookings.findByItemIdAndStatusOrderByStartDesc(booking.getItem().getId(),
                BookingStatus.APPROVED).stream().anyMatch(other -> other.getStart().isBefore(booking.getEnd())
                && other.getEnd().isAfter(booking.getStart()))) {
            throw new IllegalArgumentException("Booking overlaps");
        }
        booking.setStatus(approved ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        return BookingMapper.toDto(booking);
    }

    // Возвращает бронирование участнику аренды
    @Override
    public BookingDto get(long userId, long id) {
        Booking booking = booking(id);
        if (booking.getBooker().getId() != userId && booking.getItem().getOwner().getId() != userId) {
            throw new NotFoundException("Booking not found");
        }
        return BookingMapper.toDto(booking);
    }

    // Фильтрует бронирования по состоянию
    @Override
    public List<BookingDto> list(long userId, String state, boolean owner) {
        user(userId);
        BookingState filter;
        try {
            filter = BookingState.valueOf(state);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown state: " + state);
        }
        LocalDateTime now = LocalDateTime.now();
        List<Booking> result = owner ? bookings.findByItemOwnerIdOrderByStartDesc(userId)
                : bookings.findByBookerIdOrderByStartDesc(userId);
        return result.stream().filter(b -> switch (filter) {
            case ALL -> true;
            case CURRENT -> !b.getStart().isAfter(now) && !b.getEnd().isBefore(now);
            case PAST -> b.getEnd().isBefore(now);
            case FUTURE -> b.getStart().isAfter(now);
            case WAITING -> b.getStatus() == BookingStatus.WAITING;
            case REJECTED -> b.getStatus() == BookingStatus.REJECTED;
        }).map(BookingMapper::toDto).toList();
    }

    // Находит пользователя
    private User user(long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }

    // Находит бронирование
    private Booking booking(long id) {
        return bookings.findById(id).orElseThrow(() -> new NotFoundException("Booking not found"));
    }
}
