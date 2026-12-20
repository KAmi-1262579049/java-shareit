package ru.practicum.shareit.item;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import ru.practicum.shareit.request.ItemRequestRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.booking.dto.BookingShortDto;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.user.User;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserRepository;

// Сервис для управления вещами
@Service
@Transactional
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    // Хранилище вещей
    private final ItemRepository items;

    // Хранилище пользователей
    private final UserRepository users;

    // Репозиторий бронирований
    private final BookingRepository bookings;

    // Репозиторий отзывов
    private final CommentRepository comments;

    // Хранилище запросов вещей
    private final ItemRequestRepository requests;

    // Создаёт новую вещь и назначает её владельца
    @Override
    public ItemDto create(long userId, ItemDto dto) {
        if (dto.getName() == null || dto.getName().isBlank()
                || dto.getDescription() == null || dto.getDescription().isBlank()
                || dto.getAvailable() == null) {
            throw new IllegalArgumentException("Invalid item");
        }

        Item i = ItemMapper.toItem(dto);
        i.setId(null);
        i.setOwner(user(userId));
        if (dto.getRequestId() != null) {
            i.setRequest(requests.findById(dto.getRequestId())
                    .orElseThrow(() -> new NotFoundException("Request not found")));
        }
        return ItemMapper.toDto(items.save(i));
    }

    // Обновляет данные вещи, если пользователь является её владельцем
    @Override
    public ItemDto update(long userId, long itemId, ItemDto dto) {
        Item i = item(itemId);

        if (i.getOwner().getId() != userId) {
            throw new NotFoundException("Item is not owned by user");
        }

        if (dto.getName() != null) {
            if (dto.getName().isBlank()) {
                throw new IllegalArgumentException("Empty name");
            }
            i.setName(dto.getName());
        }

        if (dto.getDescription() != null) {
            if (dto.getDescription().isBlank()) {
                throw new IllegalArgumentException("Empty description");
            }
            i.setDescription(dto.getDescription());
        }

        if (dto.getAvailable() != null) {
            i.setAvailable(dto.getAvailable());
        }

        return ItemMapper.toDto(i);
    }

    // Возвращает информацию о вещи по её идентификатору
    @Override
    public ItemDto get(long userId, long itemId) {
        Item i = item(itemId);
        return details(i, i.getOwner().getId() == userId);
    }

    // Возвращает список всех вещей указанного владельца
    @Override
    public List<ItemDto> getByOwner(long userId) {
        user(userId);

        List<Item> list = items.findByOwnerIdOrderByIdAsc(userId);
        if (list.isEmpty()) {
            return List.of();
        }
        List<Long> ids = list.stream().map(Item::getId).toList();
        Map<Long, List<Comment>> byItem = comments.findByItemIdInOrderByCreatedAsc(ids).stream()
                .collect(Collectors.groupingBy(c -> c.getItem().getId()));
        Map<Long, List<Booking>> rentals = bookings.findByItemIdInAndStatusOrderByStartDesc(ids,
                BookingStatus.APPROVED).stream().collect(Collectors.groupingBy(b -> b.getItem().getId()));
        LocalDateTime now = LocalDateTime.now();
        return list.stream().map(i -> {
            ItemDto dto = ItemMapper.toDto(i);
            dto.setComments(byItem.getOrDefault(i.getId(), List.of()).stream().map(CommentMapper::toDto).toList());
            fillBookings(dto, rentals.getOrDefault(i.getId(), List.of()), now);
            return dto;
        }).toList();
    }

    // Ищет доступные вещи по названию или описанию
    @Override
    public List<ItemDto> search(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        return items.search(text).stream().map(ItemMapper::toDto).toList();
    }

    // Добавляет отзыв после завершённой подтверждённой аренды
    @Override
    public CommentDto comment(long userId, long itemId, CommentDto dto) {
        User author = user(userId);
        Item item = item(itemId);
        if (dto.getText() == null || dto.getText().isBlank() || !bookings
                .existsByItemIdAndBookerIdAndStatusAndEndBefore(itemId, userId,
                        BookingStatus.APPROVED, LocalDateTime.now())) {
            throw new IllegalArgumentException("Comment is not allowed");
        }
        Comment comment = new Comment();
        comment.setText(dto.getText());
        comment.setAuthor(author);
        comment.setItem(item);
        comment.setCreated(LocalDateTime.now());
        return CommentMapper.toDto(comments.save(comment));
    }

    // Добавляет отзывы и даты аренды в ответ
    private ItemDto details(Item item, boolean owner) {
        ItemDto dto = ItemMapper.toDto(item);
        dto.setComments(comments.findByItemIdOrderByCreatedAsc(item.getId()).stream()
                .map(CommentMapper::toDto).toList());
        if (owner) {
            LocalDateTime now = LocalDateTime.now();
            List<Booking> list = bookings.findByItemIdAndStatusOrderByStartDesc(item.getId(),
                    BookingStatus.APPROVED);
            fillBookings(dto, list, now);
        }
        return dto;
    }

    // Заполняет даты аренды из уже загруженных данных
    private void fillBookings(ItemDto dto, List<Booking> list, LocalDateTime now) {
        list.stream().filter(b -> !b.getStart().isAfter(now)).findFirst()
                .map(this::shortBooking).ifPresent(dto::setLastBooking);
        list.stream().filter(b -> b.getStart().isAfter(now))
                .min(java.util.Comparator.comparing(Booking::getStart))
                .map(this::shortBooking).ifPresent(dto::setNextBooking);
    }

    // Преобразует бронирование в краткий DTO
    private BookingShortDto shortBooking(Booking booking) {
        return new BookingShortDto(booking.getId(), booking.getBooker().getId(),
                booking.getStart(), booking.getEnd());
    }

    // Находит пользователя
    private User user(long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }

    // Находит вещь
    private Item item(long id) {
        return items.findById(id).orElseThrow(() -> new NotFoundException("Item not found"));
    }
}
