package com.aiworkspace.backend.repository;

import com.aiworkspace.backend.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUserByEmail() {
        User user = new User("test@example.com", "hashedPassword");
        userRepository.save(user);

        Optional<User> found = userRepository.findByEmail("test@example.com");

        assertTrue(found.isPresent());
        assertEquals("test@example.com", found.get().getEmail());
        assertEquals("hashedPassword", found.get().getPassword());
    }

    @Test
    void shouldReturnEmptyWhenEmailNotFound() {
        Optional<User> found = userRepository.findByEmail("nonexistent@example.com");
        assertFalse(found.isPresent());
    }

    @Test
    void shouldCheckEmailExists() {
        User user = new User("test@example.com", "hashedPassword");
        userRepository.save(user);

        assertTrue(userRepository.existsByEmail("test@example.com"));
        assertFalse(userRepository.existsByEmail("other@example.com"));
    }

    @Test
    void shouldNotAllowDuplicateEmail() {
        User user1 = new User("test@example.com", "password1");
        userRepository.save(user1);

        User user2 = new User("test@example.com", "password2");

        assertThrows(Exception.class, () -> userRepository.save(user2));
    }

    @Test
    void shouldSetTimestampsOnPersist() {
        User user = new User("test@example.com", "hashedPassword");
        userRepository.save(user);

        Optional<User> saved = userRepository.findByEmail("test@example.com");
        assertTrue(saved.isPresent());
        assertNotNull(saved.get().getCreatedAt());
        assertNotNull(saved.get().getUpdatedAt());
    }
}
