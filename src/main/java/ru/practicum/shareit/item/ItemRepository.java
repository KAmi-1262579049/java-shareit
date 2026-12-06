package ru.practicum.shareit.item;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.item.model.Item;

// Репозиторий вещей
public interface ItemRepository extends JpaRepository<Item, Long> {
    // Возвращает вещи владельца
    List<Item> findByOwnerIdOrderByIdAsc(long ownerId);

    // Ищет доступные вещи
    @Query("select i from Item i where i.available = true and (lower(i.name) like lower(concat('%', ?1, '%')) "
            + "or lower(i.description) like lower(concat('%', ?1, '%')))")
    List<Item> search(String text);
}
