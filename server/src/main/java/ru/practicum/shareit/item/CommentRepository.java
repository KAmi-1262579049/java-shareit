package ru.practicum.shareit.item;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.shareit.item.model.Comment;

// Репозиторий отзывов
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByItemIdOrderByCreatedAsc(long itemId);

    @EntityGraph(attributePaths = {"author", "item"})
    List<Comment> findByItemIdInOrderByCreatedAsc(List<Long> ids);
}
