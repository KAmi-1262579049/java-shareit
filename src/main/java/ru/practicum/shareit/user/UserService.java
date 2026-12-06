package ru.practicum.shareit.user;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.ConflictException;

// Сервис для управления пользователями
@Service
@Transactional
public class UserService {

    // Хранилище пользователей
    private final UserRepository storage;

    // Конструктор для внедрения хранилища
    public UserService(UserRepository storage) {
        this.storage = storage;
    }

    // Проверяет корректность и уникальность электронной почты
    private void validateEmail(String email, Long excludeId) {
        if (email == null || email.isBlank()
                || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Invalid email");
        }

        if (storage.findByEmailIgnoreCase(email).filter(u -> !u.getId().equals(excludeId)).isPresent()) {
            throw new ConflictException("Email already exists");
        }
    }

    // Создаёт нового пользователя
    public UserDto create(UserDto dto) {
        validateEmail(dto.getEmail(), null);
        User user = UserMapper.toUser(dto);
        user.setId(null);
        return UserMapper.toDto(storage.save(user));
    }

    // Обновляет данные существующего пользователя
    public UserDto update(long id, UserDto dto) {
        User u = storage.findById(id).orElseThrow(() -> new NotFoundException("User not found"));

        if (dto.getEmail() != null) {
            validateEmail(dto.getEmail(), id);
            u.setEmail(dto.getEmail());
        }

        if (dto.getName() != null) {
            u.setName(dto.getName());
        }

        return UserMapper.toDto(u);
    }

    // Возвращает пользователя по идентификатору
    public UserDto get(long id) {
        return UserMapper.toDto(storage.findById(id).orElseThrow(() -> new NotFoundException("User not found")));
    }

    // Возвращает список всех пользователей
    public List<UserDto> all() {
        return storage.findAll().stream()
                .map(UserMapper::toDto)
                .toList();
    }

    // Удаляет пользователя по идентификатору
    public void delete(long id) {
        get(id);
        storage.deleteById(id);
    }
}
