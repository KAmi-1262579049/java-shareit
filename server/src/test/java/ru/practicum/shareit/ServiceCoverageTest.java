package ru.practicum.shareit;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.*;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.exception.*;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.request.ItemRequestService;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.*;

import static org.junit.jupiter.api.Assertions.*;

// Проверяет дополнительные сценарии бизнес-логики с базой данных
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ServiceCoverageTest {
    @Autowired
    private UserService users;
    @Autowired
    private ItemService items;
    @Autowired
    private BookingService bookings;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ItemRequestService requests;
    private long owner;
    private long renter;
    private long itemId;
    private LocalDateTime now;

    @BeforeEach
    void setup() {
        owner = users.create(user("owner")).getId();
        renter = users.create(user("renter")).getId();
        itemId = items.create(owner, item()).getId();
        now = LocalDateTime.now();
    }

    // Проверяет ошибки и частичные обновления пользователей
    @Test
    void userValidation() {
        UserDto dto = user("owner");
        assertThrows(ConflictException.class, () -> users.create(dto));
        dto.setEmail(null);
        assertThrows(IllegalArgumentException.class, () -> users.create(dto));
        dto.setEmail(" ");
        assertThrows(IllegalArgumentException.class, () -> users.create(dto));
        dto.setEmail("bad");
        assertThrows(IllegalArgumentException.class, () -> users.create(dto));
        dto.setEmail("owner@example.com");
        assertEquals("owner@example.com", users.update(owner, dto).getEmail());
        dto.setEmail("renter@example.com");
        assertThrows(ConflictException.class, () -> users.update(owner, dto));
        assertThrows(NotFoundException.class, () -> users.update(-1, dto));
        assertThrows(NotFoundException.class, () -> users.get(-1));
        assertThrows(NotFoundException.class, () -> users.delete(-1));
        long temporary = users.create(user("temporary")).getId();
        users.delete(temporary);
        assertThrows(NotFoundException.class, () -> users.get(temporary));
        assertTrue(users.all().stream().anyMatch(u -> u.getId() == owner));
    }

    // Проверяет обязательные поля вещи и ошибки поиска
    @Test
    void itemValidation() {
        ItemDto dto = new ItemDto();
        assertThrows(IllegalArgumentException.class, () -> items.create(owner, dto));
        dto.setName(" ");
        assertThrows(IllegalArgumentException.class, () -> items.create(owner, dto));
        dto.setName("Tool");
        assertThrows(IllegalArgumentException.class, () -> items.create(owner, dto));
        dto.setDescription(" ");
        assertThrows(IllegalArgumentException.class, () -> items.create(owner, dto));
        dto.setDescription("Tool description");
        assertThrows(IllegalArgumentException.class, () -> items.create(owner, dto));
        dto.setAvailable(true);
        assertThrows(NotFoundException.class, () -> items.create(-1, dto));
        dto.setRequestId(-1L);
        assertThrows(NotFoundException.class, () -> items.create(owner, dto));
        assertThrows(NotFoundException.class, () -> items.get(owner, -1));
        assertThrows(NotFoundException.class, () -> items.getByOwner(-1));
        assertTrue(items.getByOwner(renter).isEmpty());
        assertTrue(items.search(null).isEmpty());
        assertTrue(items.search(" ").isEmpty());
    }

    // Проверяет частичное обновление вещи
    @Test
    void itemPatch() {
        ItemDto dto = new ItemDto();
        dto.setName(" ");
        assertThrows(IllegalArgumentException.class, () -> items.update(owner, itemId, dto));
        dto.setName("New name");
        dto.setDescription(" ");
        assertThrows(IllegalArgumentException.class, () -> items.update(owner, itemId, dto));
        dto.setDescription("New description");
        assertEquals("New description", items.update(owner, itemId, dto).getDescription());
        assertEquals("New name", items.update(owner, itemId, new ItemDto()).getName());
    }

    // Проверяет ограничения создания бронирований
    @Test
    void bookingValidation() {
        BookingRequestDto dto = booking();
        assertThrows(NotFoundException.class, () -> bookings.create(-1, dto));
        assertThrows(NotFoundException.class, () -> bookings.create(owner, dto));
        dto.setItemId(-1L);
        assertThrows(NotFoundException.class, () -> bookings.create(renter, dto));
        dto.setItemId(itemId);
        dto.setStart(null);
        assertThrows(IllegalArgumentException.class, () -> bookings.create(renter, dto));
        dto.setStart(now.plusDays(1));
        dto.setEnd(null);
        assertThrows(IllegalArgumentException.class, () -> bookings.create(renter, dto));
        dto.setStart(now.minusDays(1));
        dto.setEnd(now.plusDays(1));
        assertThrows(IllegalArgumentException.class, () -> bookings.create(renter, dto));
        dto.setStart(now.plusDays(2));
        assertThrows(IllegalArgumentException.class, () -> bookings.create(renter, dto));
        ItemDto patch = new ItemDto();
        patch.setAvailable(false);
        items.update(owner, itemId, patch);
        assertThrows(IllegalArgumentException.class, () -> bookings.create(renter, booking()));
    }

    // Проверяет подтверждение, пересечения и права доступа
    @Test
    void bookingApproval() {
        long first = bookings.create(renter, booking()).getId();
        long second = bookings.create(renter, booking()).getId();
        assertEquals(BookingStatus.APPROVED, bookings.approve(owner, first, true).getStatus());
        assertThrows(IllegalArgumentException.class, () -> bookings.approve(owner, first, false));
        assertThrows(IllegalArgumentException.class, () -> bookings.approve(owner, second, true));
        assertEquals(BookingStatus.REJECTED, bookings.approve(owner, second, false).getStatus());
        assertEquals(first, bookings.get(owner, first).getId());
        assertThrows(NotFoundException.class, () -> bookings.get(-1, first));
        assertThrows(NotFoundException.class, () -> bookings.get(owner, -1));
        assertThrows(NotFoundException.class, () -> bookings.approve(owner, -1, true));
        assertThrows(IllegalArgumentException.class, () -> bookings.list(owner, "UNKNOWN", true));
        assertThrows(NotFoundException.class, () -> bookings.list(-1, "ALL", false));
    }

    // Проверяет фильтры и даты аренды в ответах API
    @Test
    void bookingStatesAndComments() {
        Booking past = savedBooking(now.minusDays(4), now.minusDays(3), BookingStatus.APPROVED);
        Booking current = savedBooking(now.minusDays(1), now.plusDays(1), BookingStatus.APPROVED);
        Booking future = savedBooking(now.plusDays(2), now.plusDays(3), BookingStatus.APPROVED);
        savedBooking(now.plusDays(4), now.plusDays(5), BookingStatus.WAITING);
        savedBooking(now.plusDays(6), now.plusDays(7), BookingStatus.REJECTED);
        assertEquals(past.getId(), bookings.list(renter, "PAST", false).getFirst().getId());
        assertEquals(current.getId(), bookings.list(renter, "CURRENT", false).getFirst().getId());
        assertEquals(3, bookings.list(renter, "FUTURE", false).size());
        assertEquals(1, bookings.list(owner, "WAITING", true).size());
        assertEquals(1, bookings.list(owner, "REJECTED", true).size());
        assertEquals(5, bookings.list(owner, "ALL", true).size());
        CommentDto comment = new CommentDto();
        assertThrows(IllegalArgumentException.class, () -> items.comment(renter, itemId, comment));
        comment.setText(" ");
        assertThrows(IllegalArgumentException.class, () -> items.comment(renter, itemId, comment));
        comment.setText("Good tool");
        assertThrows(IllegalArgumentException.class, () -> items.comment(owner, itemId, comment));
        assertEquals("Good tool", items.comment(renter, itemId, comment).getText());
        ItemDto result = items.get(owner, itemId);
        assertEquals(current.getId(), result.getLastBooking().getId());
        assertEquals(future.getId(), result.getNextBooking().getId());
        assertEquals(1, result.getComments().size());
        assertNull(items.get(renter, itemId).getLastBooking());
        assertEquals(1, items.getByOwner(owner).getFirst().getComments().size());
    }

    // Проверяет ответы на запросы и ошибки пагинации
    @Test
    void requestValidationAndAnswers() {
        ItemRequestDto dto = new ItemRequestDto();
        assertThrows(IllegalArgumentException.class, () -> requests.create(owner, dto));
        dto.setDescription(" ");
        assertThrows(IllegalArgumentException.class, () -> requests.create(owner, dto));
        dto.setDescription("Need tool");
        assertThrows(NotFoundException.class, () -> requests.create(-1, dto));
        assertThrows(IllegalArgumentException.class, () -> requests.all(owner, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> requests.all(owner, 0, 0));
        assertThrows(NotFoundException.class, () -> requests.get(owner, -1));
        assertEquals(List.of(), requests.own(renter));
        long id = requests.create(renter, dto).getId();
        ItemDto answer = item();
        answer.setRequestId(id);
        long answerId = items.create(owner, answer).getId();
        assertEquals(answerId, requests.get(owner, id).getItems().getFirst().id());
        assertEquals(1, requests.own(renter).size());
        assertEquals(1, requests.all(owner, 0, 1).size());
        assertTrue(requests.all(owner, 1, 1).isEmpty());
    }

    private Booking savedBooking(LocalDateTime start, LocalDateTime end, BookingStatus status) {
        Booking booking = new Booking();
        booking.setItem(itemRepository.findById(itemId).orElseThrow());
        booking.setBooker(userRepository.findById(renter).orElseThrow());
        booking.setStart(start);
        booking.setEnd(end);
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    private BookingRequestDto booking() {
        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(itemId);
        dto.setStart(now.plusDays(1));
        dto.setEnd(now.plusDays(2));
        return dto;
    }

    private UserDto user(String name) {
        UserDto dto = new UserDto();
        dto.setName(name);
        dto.setEmail(name + "@example.com");
        return dto;
    }

    private ItemDto item() {
        ItemDto dto = new ItemDto();
        dto.setName("Tool");
        dto.setDescription("Useful tool");
        dto.setAvailable(true);
        return dto;
    }
}
