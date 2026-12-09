package com.example.gameflixproject.service;

import com.example.gameflixproject.config.JwtConfig;
import com.example.gameflixproject.entity.User;
import com.example.gameflixproject.repository.UserRepository;
import java.util.Optional;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountTokenTest {
    @Test
    void oldToken_ShouldFailAfterLogoutAndNewTokenShouldWork() {
        var users = mock(UserRepository.class);
        var user = new User();
        user.setId(1L);
        when(users.findById(1L)).thenReturn(Optional.of(user));
        var key = new SecretKeySpec(new byte[32], "HmacSHA256"); // Test-only key.
        var config = new JwtConfig();
        var tokens = new JwtService(config.jwtEncoder(key), "gameflix-api", 60);
        var decoder = config.jwtDecoder(key, users, "gameflix-api");
        String oldToken = tokens.createToken(user);
        assertEquals("1", decoder.decode(oldToken).getSubject());
        user.setTokenVersion(1);
        assertThrows(JwtException.class, () -> decoder.decode(oldToken));
        assertEquals("1", decoder.decode(tokens.createToken(user)).getSubject());
    }

    @Test
    void token_ShouldFailWhenAccountNoLongerExists() {
        var users = mock(UserRepository.class);
        when(users.findById(1L)).thenReturn(Optional.empty());
        var user = new User();
        user.setId(1L);
        var key = new SecretKeySpec(new byte[32], "HmacSHA256");
        var config = new JwtConfig();
        var tokens = new JwtService(config.jwtEncoder(key), "gameflix-api", 60);
        var decoder = config.jwtDecoder(key, users, "gameflix-api");
        assertThrows(JwtException.class, () -> decoder.decode(tokens.createToken(user)));
    }
}
