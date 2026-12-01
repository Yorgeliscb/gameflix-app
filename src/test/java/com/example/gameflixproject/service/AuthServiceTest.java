package com.example.gameflixproject.service;

import com.example.gameflixproject.config.PasswordConfig;
import com.example.gameflixproject.dto.LoginRequest;
import com.example.gameflixproject.dto.LoginResponse;
import com.example.gameflixproject.dto.RegisterRequest;
import com.example.gameflixproject.dto.UserResponse;
import com.example.gameflixproject.entity.User;
import com.example.gameflixproject.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = {AuthService.class, PasswordConfig.class})
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserRepository users;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void register_ShouldSaveUserWithHashedPassword() {
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail("alex@example.com");
        when(users.saveAndFlush(any(User.class))).thenReturn(savedUser);

        RegisterRequest request = new RegisterRequest(
                "alex@example.com", "Password123!", "Alex", "Rivera");
        UserResponse response = authService.register(request);

        // Capture the user sent to the repository and check the password hash.
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(captor.capture());
        User user = captor.getValue();
        assertEquals("alex@example.com", user.getEmail());
        assertNotEquals("Password123!", user.getPassword());
        assertTrue(passwordEncoder.matches("Password123!", user.getPassword()));
        assertEquals(1L, response.id());
    }

    @Test
    void login_ShouldReturnTokenForCorrectPassword() {
        User user = new User();
        user.setEmail("alex@example.com");
        user.setPassword(passwordEncoder.encode("Password123!"));
        when(users.findByEmail("alex@example.com")).thenReturn(Optional.of(user));
        when(jwtService.createToken(user)).thenReturn("test-token");
        when(jwtService.expiresInSeconds()).thenReturn(3600L);

        LoginResponse response = authService.login(
                new LoginRequest("alex@example.com", "Password123!"));

        assertEquals("test-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());
    }

    @Test
    void login_ShouldRejectWrongPassword() {
        User user = new User();
        user.setEmail("alex@example.com");
        user.setPassword(passwordEncoder.encode("Password123!"));
        when(users.findByEmail("alex@example.com")).thenReturn(Optional.of(user));

        assertThrows(BadCredentialsException.class, () -> authService.login(
                new LoginRequest("alex@example.com", "WrongPassword!")));

        verifyNoInteractions(jwtService);
    }
}
