package ru.practicum.shareit.request;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.dto.ItemAnswerDto;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.User;

// Управляет запросами вещей
@Service
@Transactional
@RequiredArgsConstructor
public class ItemRequestService {
    private final ItemRequestRepository requests;
    private final ItemRepository items;
    private final UserRepository users;

    // Создаёт запрос от существующего пользователя
    public ItemRequestDto create(long userId, ItemRequestDto input) {
        if (input.getDescription() == null || input.getDescription().isBlank()) {
            throw new IllegalArgumentException("Invalid description");
        }
        User user = user(userId);
        ItemRequest request = new ItemRequest();
        request.setDescription(input.getDescription());
        request.setCreated(LocalDateTime.now());
        request.setRequestor(user);
        return map(requests.save(request), List.of());
    }

    // Возвращает собственные запросы
    public List<ItemRequestDto> own(long userId) {
        user(userId);
        return details(requests.findByRequestorIdOrderByCreatedDescIdDesc(userId));
    }

    // Возвращает чужие запросы с необязательной пагинацией
    public List<ItemRequestDto> all(long userId, int from, int size) {
        if (from < 0 || size <= 0) {
            throw new IllegalArgumentException("Invalid pagination");
        }
        user(userId);
        return details(requests.findByRequestorIdNotOrderByCreatedDescIdDesc(userId)
                .stream().skip(from).limit(size).toList());
    }

    // Возвращает конкретный запрос
    public ItemRequestDto get(long userId, long id) {
        user(userId);
        return details(List.of(requests.findById(id)
                .orElseThrow(() -> new NotFoundException("Request not found")))).getFirst();
    }

    // Загружает ответы одним пакетным запросом
    private List<ItemRequestDto> details(List<ItemRequest> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        Map<Long, List<Item>> answers = items.findByRequestIdInOrderByIdAsc(
                list.stream().map(ItemRequest::getId).toList()).stream()
                .collect(Collectors.groupingBy(i -> i.getRequest().getId()));
        return list.stream().map(r -> map(r, answers.getOrDefault(r.getId(), List.of()))).toList();
    }

    // Формирует ответ API
    private ItemRequestDto map(ItemRequest request, List<Item> answers) {
        ItemRequestDto dto = new ItemRequestDto();
        dto.setId(request.getId());
        dto.setDescription(request.getDescription());
        dto.setCreated(request.getCreated());
        dto.setItems(answers.stream().map(i -> new ItemAnswerDto(i.getId(), i.getName(), i.getOwner().getId()))
                .toList());
        return dto;
    }

    // Проверяет существование пользователя
    private User user(long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
