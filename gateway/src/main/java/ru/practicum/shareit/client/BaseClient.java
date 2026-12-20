package ru.practicum.shareit.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.Map;

// Передаёт запрос серверу и сохраняет его HTTP-статус
@Component
public class BaseClient {
    private final RestTemplate rest;
    private final String url;

    public BaseClient(RestTemplateBuilder builder, @Value("${shareit-server.url}") String url) {
        this.rest = builder.requestFactory(() -> new org.springframework.http.client.JdkClientHttpRequestFactory())
                .build();
        this.url = url;
    }

    // Выполняет REST-вызов с идентификатором пользователя и параметрами
    public ResponseEntity<byte[]> send(HttpMethod method, String path, Long userId, Object body,
                                       Map<String, ?> params) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (userId != null) {
            headers.set("X-Sharer-User-Id", userId.toString());
        }
        UriComponentsBuilder uri = UriComponentsBuilder.fromUriString(url + path);
        params.forEach((key, value) -> uri.queryParam(key, "{" + key + "}"));
        try {
            ResponseEntity<byte[]> response = rest.exchange(uri.encode().buildAndExpand(params).toUri(), method,
                    new HttpEntity<>(body, headers), byte[].class);
            return response(response.getStatusCode(), response.getHeaders(), response.getBody());
        } catch (RestClientResponseException e) {
            return response(e.getStatusCode(), e.getResponseHeaders(), e.getResponseBodyAsByteArray());
        }
    }

    // Не копирует транспортные заголовки внутреннего сервера
    private ResponseEntity<byte[]> response(HttpStatusCode status, HttpHeaders headers, byte[] body) {
        HttpHeaders result = new HttpHeaders();
        if (headers != null && headers.getContentType() != null) {
            result.setContentType(headers.getContentType());
        }
        return new ResponseEntity<>(body, result, status);
    }
}
