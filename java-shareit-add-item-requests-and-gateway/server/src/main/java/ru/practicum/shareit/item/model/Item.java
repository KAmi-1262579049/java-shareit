package ru.practicum.shareit.item.model;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.request.ItemRequest;

// Модель вещи, доступной для аренды
@Getter
@Setter
@Entity
@Table(name = "items")
public class Item {

    // Уникальный идентификатор вещи
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Название вещи
    private String name;

    // Описание вещи
    private String description;

    // Статус доступности вещи для аренды
    @Column(name = "is_available")
    private Boolean available;

    // Пользователь, которому принадлежит вещь
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    // Запрос, на основании которого добавлена вещь
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private ItemRequest request;
}
