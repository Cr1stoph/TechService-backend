package com.techservice.backend;

import com.techservice.backend.config.DataInitializer;
import com.techservice.backend.repository.UserRepository;
import com.techservice.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BootstrapCredentialsTests {

    @Test
    void jwtServiceRejectsMissingOrShortSigningSecret() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("", 900_000));
        assertThrows(IllegalArgumentException.class, () -> new JwtService("short", 900_000));
    }

    @Test
    void bootstrapRequiresPasswordOnlyWhenCreatingAdmin() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        when(userRepository.existsByEmail("admin@techservice.cl")).thenReturn(false);
        DataInitializer initializer = new DataInitializer(
                userRepository,
                passwordEncoder,
                "Administrador TechService",
                "admin@techservice.cl",
                ""
        );

        assertThrows(IllegalStateException.class, initializer::run);

        when(userRepository.existsByEmail("admin@techservice.cl")).thenReturn(true);
        assertDoesNotThrow(() -> initializer.run());
    }
}
