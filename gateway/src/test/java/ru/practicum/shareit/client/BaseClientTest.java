package ru.practicum.shareit.client;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

// Проверяет HTTP-взаимодействие шлюза с сервером
class BaseClientTest {
    private BaseClient client;
    private MockRestServiceServer server;

    @BeforeEach
    void setup() {
        client = new BaseClient(new RestTemplateBuilder(), "http://localhost:9090");
        RestTemplate rest = (RestTemplate) ReflectionTestUtils.getField(client, "rest");
        server = MockRestServiceServer.bindTo(rest).build();
    }

    @Test
    void forwardsQueryAndHeader() {
        server.expect(requestTo("http://localhost:9090/items/search?text=a%20b"))
                .andExpect(method(HttpMethod.GET)).andExpect(header("X-Sharer-User-Id", "7"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        var result = client.send(HttpMethod.GET, "/items/search", 7L, null, Map.of("text", "a b"));
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, result.getHeaders().getContentType());
        assertArrayEquals(new byte[]{91, 93}, result.getBody());
        server.verify();
    }

    @Test
    void preservesServerError() {
        server.expect(requestTo("http://localhost:9090/users/1"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).body("missing").contentType(MediaType.TEXT_PLAIN));
        var result = client.send(HttpMethod.GET, "/users/1", null, null, Map.of());
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals(MediaType.TEXT_PLAIN, result.getHeaders().getContentType());
        server.verify();
    }

    @Test
    void preservesEmptyResponse() {
        server.expect(requestTo("http://localhost:9090/users/1"))
                .andExpect(method(HttpMethod.DELETE)).andRespond(withNoContent());
        var result = client.send(HttpMethod.DELETE, "/users/1", null, null, Map.of());
        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        assertNull(result.getHeaders().getContentType());
        server.verify();
    }
}
