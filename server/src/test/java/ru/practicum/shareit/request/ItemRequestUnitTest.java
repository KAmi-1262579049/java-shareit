package ru.practicum.shareit.request;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Проверяет бизнес-логику запросов без базы данных
class ItemRequestUnitTest {
    private final ItemRequestRepository requests = mock(ItemRequestRepository.class);
    private final ItemRepository items = mock(ItemRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final ItemRequestService service = new ItemRequestService(requests, items, users);

    @Test
    void createsRequest() {
        User user = new User();
        user.setId(1L);
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(requests.save(any(ItemRequest.class))).thenAnswer(invocation -> {
            ItemRequest request = invocation.getArgument(0);
            request.setId(2L);
            return request;
        });
        ItemRequestDto input = new ItemRequestDto();
        input.setDescription("Need drill");
        ItemRequestDto result = service.create(1L, input);
        assertEquals(2L, result.getId());
        assertEquals(input.getDescription(), result.getDescription());
        assertNotNull(result.getCreated());
        assertTrue(result.getItems().isEmpty());
    }

    @Test
    void rejectsMissingUser() {
        ItemRequestDto input = new ItemRequestDto();
        input.setDescription("Need drill");
        assertThrows(NotFoundException.class, () -> service.create(1L, input));
        verifyNoInteractions(requests, items);
    }

    @Test
    void rejectsBlankDescription() {
        ItemRequestDto input = new ItemRequestDto();
        input.setDescription(" ");
        assertThrows(IllegalArgumentException.class, () -> service.create(1L, input));
        verifyNoInteractions(requests, items, users);
    }
}
