package com.aiworkspace.backend.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUserWithRequiredFields() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");

        assertNotNull(user);
        assertEquals("test@example.com", user.getEmail());
        assertEquals("hashedPassword", user.getPassword());
    }

    @Test
    void shouldCreateUserWithConstructor() {
        User user = new User("test@example.com", "hashedPassword");

        assertEquals("test@example.com", user.getEmail());
        assertEquals("hashedPassword", user.getPassword());
    }

    @Test
    void shouldAllowSettingAllFields() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");

        assertEquals(1L, user.getId());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("hashedPassword", user.getPassword());
    }
}
