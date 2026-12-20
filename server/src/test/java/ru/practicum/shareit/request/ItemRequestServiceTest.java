package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.exception.NotFoundException;

import static org.junit.jupiter.api.Assertions.*;

// Проверяет запросы и ответы с реальной тестовой базой
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemRequestServiceTest {
    @Autowired
    private ItemRequestService requests;
    @Autowired
    private UserService users;
    @Autowired
    private ItemService items;

    @Test
    void createsListsAndAnswersRequests() {
        long author = user("author");
        long owner = user("owner");
        ItemRequestDto input = new ItemRequestDto();
        input.setDescription("Need a drill");
        long id = requests.create(author, input).getId();
        long newer = requests.create(author, input).getId();
        assertEquals(newer, requests.own(author).getFirst().getId());
        assertEquals(2, requests.all(owner, 0, 10).size());
        assertTrue(requests.all(author, 0, 10).isEmpty());
        ItemDto item = new ItemDto();
        item.setName("Drill");
        item.setDescription("Electric drill");
        item.setAvailable(true);
        item.setRequestId(id);
        long itemId = items.create(owner, item).getId();
        assertEquals(itemId, requests.get(owner, id).getItems().getFirst().id());
        assertEquals(owner, requests.get(author, id).getItems().getFirst().ownerId());
        assertThrows(NotFoundException.class, () -> requests.get(owner, Long.MAX_VALUE));
    }

    private long user(String name) {
        UserDto dto = new UserDto();
        dto.setName(name);
        dto.setEmail(name + "@example.com");
        return users.create(dto).getId();
    }
}
