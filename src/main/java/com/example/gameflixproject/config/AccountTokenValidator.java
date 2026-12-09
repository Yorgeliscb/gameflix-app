package com.example.gameflixproject.config;

import com.example.gameflixproject.repository.UserRepository;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.Jwt;

public class AccountTokenValidator implements OAuth2TokenValidator<Jwt> {
    private final UserRepository users;
    public AccountTokenValidator(UserRepository users) { this.users = users; }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        try {
            Number version = token.getClaim("ver");
            // Tokens issued before this feature have version zero.
            int expected = version == null ? 0 : version.intValue();
            if (users.findById(Long.parseLong(token.getSubject()))
                    .filter(user -> user.getTokenVersion() == expected).isPresent()) {
                return OAuth2TokenValidatorResult.success();
            }
        } catch (NumberFormatException | ClassCastException ignored) {
            // Malformed claims must fail authentication, not produce a server error.
        }
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Session ended", null));
    }
}
