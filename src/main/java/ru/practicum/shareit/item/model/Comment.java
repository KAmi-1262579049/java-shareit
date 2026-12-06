package ru.practicum.shareit.item.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Data;
import ru.practicum.shareit.user.User;

// Отзыв арендатора о вещи
@Data
@Entity
@Table(name = "comments")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String text;
    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;
    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;
    private LocalDateTime created;
}
