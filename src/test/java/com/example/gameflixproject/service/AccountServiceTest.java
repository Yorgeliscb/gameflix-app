package com.example.gameflixproject.service;

import com.example.gameflixproject.config.*;
import com.example.gameflixproject.dto.*;
import com.example.gameflixproject.entity.User;
import com.example.gameflixproject.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = {AccountService.class, PasswordConfig.class})
class AccountServiceTest {
    @Autowired AccountService accounts;
    @Autowired PasswordEncoder passwords;
    @MockitoBean UserRepository users;
    User user;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setEmail("alex@example.com");
        user.setPassword(passwords.encode("Original123!"));
        when(users.findLockedById(1L)).thenReturn(Optional.of(user));
        when(users.save(user)).thenReturn(user);
    }

    @Test
    void update_ShouldSaveTrimmedNamesForCurrentAccount() {
        var response = accounts.update(1L, new UpdateAccountRequest(" Alex ", " Rivera "));
        assertEquals("Alex", response.firstName());
        assertEquals("Rivera", response.lastName());
        assertEquals("alex@example.com", response.email());
        verify(users).save(user);
    }

    @Test
    void changePassword_ShouldHashNewPasswordAndEndOldSessions() {
        accounts.changePassword(1L, new ChangePasswordRequest("Original123!", "Replacement123!"));
        assertTrue(passwords.matches("Replacement123!", user.getPassword()));
        assertFalse(passwords.matches("Original123!", user.getPassword()));
        assertEquals(1, user.getTokenVersion());
        verify(users).save(user);
    }

    @Test
    void changePassword_ShouldRejectWrongCurrentPassword() {
        var error = assertThrows(ResponseStatusException.class, () -> accounts.changePassword(
                1L, new ChangePasswordRequest("Wrong123!", "Replacement123!")));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertTrue(passwords.matches("Original123!", user.getPassword()));
        assertEquals(0, user.getTokenVersion());
        verify(users, never()).save(user);
    }

    @Test
    void changePassword_ShouldRejectSamePasswordAndMultibyteOverflow() {
        assertThrows(ResponseStatusException.class, () -> accounts.changePassword(
                1L, new ChangePasswordRequest("Original123!", "Original123!")));
        assertThrows(ResponseStatusException.class, () -> accounts.changePassword(
                1L, new ChangePasswordRequest("Original123!", "\u00e9".repeat(37))));
        verify(users, never()).save(user);
    }

    @Test
    void theme_ShouldPersistWithoutChangingNamesOrRevokingSession() {
        user.setFirstName("Alex");
        var response = accounts.updateTheme(1L, new ThemeRequest("dark"));
        assertEquals("dark", response.theme());
        assertEquals("Alex", response.firstName());
        assertEquals(0, user.getTokenVersion());
        verify(users).save(user);
    }

    @Test
    void logout_ShouldIncrementVersionAndSave() {
        accounts.logout(1L);
        assertEquals(1, user.getTokenVersion());
        verify(users).save(user);
    }

    @Test
    void update_ShouldRejectMissingAccount() {
        when(users.findLockedById(1L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class,
                () -> accounts.update(1L, new UpdateAccountRequest("Alex", "Rivera")));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verify(users, never()).save(any());
    }
}
