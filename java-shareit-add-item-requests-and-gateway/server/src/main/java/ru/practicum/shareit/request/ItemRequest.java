package ru.practicum.shareit.request;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import ru.practicum.shareit.user.User;

// Класс для хранения информации о запросе вещи
@Getter
@Setter
@Entity
@Table(name = "requests")
public class ItemRequest {

    // Уникальный идентификатор запроса
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Описание запрашиваемой вещи
    private String description;

    // Пользователь, создавший запрос
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requestor_id")
    private User requestor;

    // Дата и время создания запроса
    private LocalDateTime created;
}
