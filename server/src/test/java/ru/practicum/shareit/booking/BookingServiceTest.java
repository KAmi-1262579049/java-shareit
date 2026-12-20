package ru.practicum.shareit.booking;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.user.UserService;

import static org.junit.jupiter.api.Assertions.*;

// Проверяет жизненный цикл бронирования
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookingServiceTest {
    @Autowired
    private BookingService bookings;
    @Autowired
    private UserService users;
    @Autowired
    private ItemService items;

    @Test
    void createsApprovesAndListsBooking() {
        long owner = user("owner");
        long renter = user("renter");
        ItemDto item = new ItemDto();
        item.setName("Drill");
        item.setDescription("Electric drill");
        item.setAvailable(true);
        BookingRequestDto input = new BookingRequestDto();
        input.setItemId(items.create(owner, item).getId());
        input.setStart(LocalDateTime.now().plusDays(1));
        input.setEnd(input.getStart().plusDays(1));
        long id = bookings.create(renter, input).getId();
        assertEquals(BookingStatus.WAITING, bookings.get(renter, id).getStatus());
        assertThrows(ForbiddenException.class, () -> bookings.approve(renter, id, true));
        assertEquals(BookingStatus.APPROVED, bookings.approve(owner, id, true).getStatus());
        assertEquals(1, bookings.list(owner, "FUTURE", true).size());
        assertEquals(id, bookings.list(renter, "ALL", false).getFirst().getId());
    }

    private long user(String name) {
        UserDto dto = new UserDto();
        dto.setName(name);
        dto.setEmail(name + "@example.com");
        return users.create(dto).getId();
    }
}
