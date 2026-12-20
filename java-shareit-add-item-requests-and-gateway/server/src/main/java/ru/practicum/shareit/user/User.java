package ru.practicum.shareit.user;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;

// Модель пользователя сервиса ShareIt
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    // Уникальный идентификатор пользователя
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Имя пользователя
    private String name;

    // Электронная почта пользователя
    private String email;
}
