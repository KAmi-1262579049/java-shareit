package ru.practicum.shareit.request;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// Хранилище запросов вещей
public interface ItemRequestRepository extends JpaRepository<ItemRequest, Long> {
    List<ItemRequest> findByRequestorIdOrderByCreatedDescIdDesc(long id);

    List<ItemRequest> findByRequestorIdNotOrderByCreatedDescIdDesc(long id);
}
