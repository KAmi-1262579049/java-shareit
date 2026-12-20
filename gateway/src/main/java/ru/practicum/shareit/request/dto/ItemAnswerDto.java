package ru.practicum.shareit.request.dto;

// Краткие сведения о вещи, предложенной в ответ на запрос
public record ItemAnswerDto(Long id, String name, Long ownerId) {
}
