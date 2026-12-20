package ru.practicum.shareit.request.dto;

import java.time.LocalDateTime;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// Данные запроса и предложенных вещей
@Data
public class ItemRequestDto {
    private Long id;
    @NotBlank
    private String description;
    private LocalDateTime created;
    private List<ItemAnswerDto> items = List.of();
}
