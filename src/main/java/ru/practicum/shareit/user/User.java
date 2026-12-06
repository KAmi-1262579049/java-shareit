package ru.practicum.shareit.user;

import lombok.Data;
import jakarta.persistence.*;

// Модель пользователя сервиса ShareIt
@Data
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
