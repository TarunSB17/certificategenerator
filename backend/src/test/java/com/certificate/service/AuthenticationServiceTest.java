package com.certificate.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.certificate.config.JwtConfig;
import com.certificate.exception.AuthenticationException;
import com.certificate.model.User;
import com.certificate.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtConfig jwtConfig;

    @InjectMocks
    private AuthenticationService authenticationService;

    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_PASSWORD = "password123";

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtConfig.generateToken(anyString())).thenReturn("testToken");
    }

    @Test
    void testRegisterNewUser() {
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(new User());

        User user = authenticationService.register(TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD);

        // Verify user is not null
        assert user != null;
    }

    @Test
    void testRegisterUsernameExists() {
        when(userRepository.existsByUsername(anyString())).thenReturn(true);

        assertThrows(AuthenticationException.class, () ->
            authenticationService.register(TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD)
        );
    }

    @Test
    void testRegisterEmailExists() {
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(AuthenticationException.class, () ->
            authenticationService.register(TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD)
        );
    }

    @Test
    void testLoginSuccess() {
        User user = new User();
        user.setUsername(TEST_USERNAME);
        user.setEmail(TEST_EMAIL);
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail(anyString())).thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        String token = authenticationService.login(TEST_EMAIL, TEST_PASSWORD);

        assert token != null;
    }

    @Test
    void testLoginInvalidCredentials() {
        when(userRepository.findByEmail(anyString())).thenReturn(java.util.Optional.of(new User()));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(AuthenticationException.class, () ->
            authenticationService.login(TEST_EMAIL, TEST_PASSWORD)
        );
    }
}
