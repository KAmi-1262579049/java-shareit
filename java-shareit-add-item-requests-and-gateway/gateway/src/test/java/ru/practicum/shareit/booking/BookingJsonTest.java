package ru.practicum.shareit.booking;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

import static org.assertj.core.api.Assertions.assertThat;

// Проверяет формат дат бронирования в JSON
@JsonTest
class BookingJsonTest {
    @Autowired
    private JacksonTester<BookingRequestDto> json;

    @Test
    void serializesDates() throws Exception {
        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(1L);
        dto.setStart(LocalDateTime.of(2099, 1, 1, 10, 0));
        dto.setEnd(dto.getStart().plusDays(1));
        assertThat(json.write(dto)).extractingJsonPathStringValue("$.start").isEqualTo("2099-01-01T10:00:00");
        assertThat(json.parse(json.write(dto).getJson()).getObject().getEnd()).isEqualTo(dto.getEnd());
    }
}
