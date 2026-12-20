package ru.practicum.shareit.booking;

import java.time.LocalDateTime;
import lombok.Data;
import jakarta.persistence.*;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

// Модель бронирования вещи
@Data
@Entity
@Table(name = "bookings")
public class Booking {

    // Уникальный идентификатор бронирования
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Дата и время начала бронирования
    @Column(name = "start_date")
    private LocalDateTime start;

    // Дата и время окончания бронирования
    @Column(name = "end_date")
    private LocalDateTime end;

    // Вещь, которую бронирует пользователь
    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;

    // Пользователь, который бронирует вещь
    @ManyToOne
    @JoinColumn(name = "booker_id")
    private User booker;

    // Текущий статус бронирования
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
}
