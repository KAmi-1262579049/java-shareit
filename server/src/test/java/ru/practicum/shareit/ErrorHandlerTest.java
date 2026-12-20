package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import ru.practicum.shareit.exception.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Проверяет преобразование исключений в HTTP-ответы
class ErrorHandlerTest {
    @Test
    void mapsExceptions() {
        ErrorHandler handler = new ErrorHandler();
        assertEquals(HttpStatus.NOT_FOUND, handler.handleNotFound(new NotFoundException("missing")).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, handler.handleForbidden(new ForbiddenException("denied")).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, handler.handleConflict(new ConflictException("duplicate")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, handler.handleBadRequest(new IllegalArgumentException("invalid")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, handler.handleValidation(new Exception()).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, handler.handleIntegrity(new Exception()).getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, handler.handleException(new Exception()).getStatusCode());
    }
}
