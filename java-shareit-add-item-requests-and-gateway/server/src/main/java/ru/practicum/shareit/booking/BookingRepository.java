package ru.practicum.shareit.booking;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;

// Репозиторий бронирований
public interface BookingRepository extends JpaRepository<Booking, Long> {
    // Бронирования арендатора
    List<Booking> findByBookerIdOrderByStartDesc(long id);

    // Бронирования владельца
    List<Booking> findByItemOwnerIdOrderByStartDesc(long id);

    // Подтверждённые бронирования вещи
    List<Booking> findByItemIdAndStatusOrderByStartDesc(long id, BookingStatus status);

    // Загружает подтверждённые бронирования нескольких вещей
    @EntityGraph(attributePaths = {"booker", "item"})
    List<Booking> findByItemIdInAndStatusOrderByStartDesc(List<Long> ids, BookingStatus status);

    // Проверяет завершённую аренду
    boolean existsByItemIdAndBookerIdAndStatusAndEndBefore(long itemId, long bookerId,
                                                           BookingStatus status, LocalDateTime end);
}
