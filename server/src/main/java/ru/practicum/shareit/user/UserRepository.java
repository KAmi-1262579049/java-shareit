package ru.practicum.shareit.user;

import org.springframework.data.jpa.repository.JpaRepository;

// Репозиторий пользователей
public interface UserRepository extends JpaRepository<User, Long> {
    // Находит пользователя по электронной почте
    java.util.Optional<User> findByEmailIgnoreCase(String email);
}
