package ru.practicum.shareit;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.client.BaseClient;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Проверяет маршрутизацию и валидацию всех публичных эндпоинтов
@WebMvcTest
class GatewayControllerTest {
    @Autowired
    private MockMvc mvc;
    @MockBean
    private BaseClient client;

    static Stream<Arguments> endpoints() {
        String user = "{\"name\":\"User\",\"email\":\"user@example.com\"}";
        String item = "{\"name\":\"Drill\",\"description\":\"Tool\",\"available\":true}";
        String booking = "{\"itemId\":1,\"start\":\"2099-01-01T10:00:00\","
                + "\"end\":\"2099-01-02T10:00:00\"}";
        return Stream.of(
                Arguments.of("POST", "/users", user), Arguments.of("PATCH", "/users/1", user),
                Arguments.of("GET", "/users/1", ""), Arguments.of("GET", "/users", ""),
                Arguments.of("DELETE", "/users/1", ""), Arguments.of("POST", "/items", item),
                Arguments.of("PATCH", "/items/1", item), Arguments.of("GET", "/items/1", ""),
                Arguments.of("GET", "/items", ""), Arguments.of("GET", "/items/search?text=drill", ""),
                Arguments.of("POST", "/items/1/comment", "{\"text\":\"Good\"}"),
                Arguments.of("POST", "/bookings", booking),
                Arguments.of("PATCH", "/bookings/1?approved=true", ""),
                Arguments.of("GET", "/bookings/1", ""), Arguments.of("GET", "/bookings", ""),
                Arguments.of("GET", "/bookings/owner", ""),
                Arguments.of("POST", "/requests", "{\"description\":\"Need drill\"}"),
                Arguments.of("GET", "/requests", ""), Arguments.of("GET", "/requests/all", ""),
                Arguments.of("GET", "/requests/1", ""));
    }

    @ParameterizedTest
    @MethodSource("endpoints")
    void forwardsValidRequest(String method, String path, String body) throws Exception {
        when(client.send(any(), anyString(), nullable(Long.class), nullable(Object.class), anyMap()))
                .thenReturn(ResponseEntity.ok(new byte[0]));
        mvc.perform(request(HttpMethod.valueOf(method), path).header("X-Sharer-User-Id", 1)
                .contentType("application/json").content(body)).andExpect(status().isOk());
        verify(client).send(any(), anyString(), nullable(Long.class), nullable(Object.class), anyMap());
    }

    @Test
    void rejectsInvalidRequestBeforeForwarding() throws Exception {
        mvc.perform(post("/requests").header("X-Sharer-User-Id", 1)
                .contentType("application/json").content("{\"description\":\" \"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(client);
    }
}
