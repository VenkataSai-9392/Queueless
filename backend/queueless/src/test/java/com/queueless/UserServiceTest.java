package com.queueless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.queueless.entity.User;
import com.queueless.repository.UserRepository;
import com.queueless.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void registerNormalizesEmailAndHashesPassword() {
        User input = new User();
        input.setFullName("  Asha Rao ");
        input.setEmail("  Asha.Rao@Example.COM ");
        input.setPhone("9876543210");
        input.setPassword("secret1234");

        when(userRepository.existsByEmail("asha.rao@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.registerUser(input);

        assertEquals("asha.rao@example.com", saved.getEmail());
        assertEquals("Asha Rao", saved.getFullName());
        assertNotEquals("secret1234", saved.getPassword());
    }

    @Test
    void duplicateEmailThrowsConflictState() {
        User input = new User();
        input.setFullName("Asha");
        input.setEmail("asha@example.com");
        input.setPhone("9876543210");
        input.setPassword("secret1234");

        when(userRepository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> userService.registerUser(input));
    }

    @Test
    void loginRejectsWrongPassword() {
        User stored = new User();
        stored.setEmail("asha@example.com");
        stored.setPassword("$2a$10$7EqJtq98hPqEX7fNZaFWoOHiH1u6H3z8h7rY8wN9y3s9i7e2sR8G.");

        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(stored));

        assertThrows(IllegalArgumentException.class,
                () -> userService.loginUser("Asha@Example.com", "wrong-pass"));
    }
}
