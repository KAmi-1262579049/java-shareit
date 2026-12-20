# ShareIt — часть 3

Java 21, Spring Boot 3.3.2, Maven, PostgreSQL.

- gateway: публичный REST API и валидация, порт 8080.
- server: бизнес-логика и JPA, порт 9090.
- db: PostgreSQL, порт 5432.

## Сборка и запуск

```bash
mvn clean verify
mvn clean verify -P check
mvn clean package -DskipTests
docker compose up --build
```

Публичные запросы отправляются на http://localhost:8080.
Для остановки: `docker compose down`.

## Запросы вещей

POST /requests, GET /requests, GET /requests/all, GET /requests/{requestId}.
Заголовок X-Sharer-User-Id обязателен. POST /items принимает необязательный requestId.
GET /requests/all поддерживает необязательные from и size.

## Тесты

`mvn test` — модульные, интеграционные (H2), MockMvc и JsonTest.
`mvn verify -P coverage` — проверка покрытия с исходными порогами JaCoCo.
Файлы checkstyle.xml и suppressions.xml сохранены без изменений.
