package ru.practicum.shareit.exception;

// Исключение при отсутствии прав на выполнение операции
public class ForbiddenException extends RuntimeException {

    // Создаёт исключение с сообщением об ошибке
    public ForbiddenException(String message) {
        super(message);
    }
}
