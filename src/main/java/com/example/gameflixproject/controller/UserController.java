package com.example.gameflixproject.controller;

import com.example.gameflixproject.dto.UserResponse;
import com.example.gameflixproject.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository users;
    private final com.example.gameflixproject.service.AccountService accounts;

    public UserController(UserRepository users, com.example.gameflixproject.service.AccountService accounts) {
        this.users = users;
        this.accounts = accounts;
    }

    @org.springframework.web.bind.annotation.PutMapping("/me")
    public UserResponse update(@AuthenticationPrincipal Jwt jwt,
            @jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody
            com.example.gameflixproject.dto.UpdateAccountRequest request) {
        return accounts.update(Long.parseLong(jwt.getSubject()), request);
    }

    @org.springframework.web.bind.annotation.PutMapping("/me/preferences")
    public UserResponse preferences(@AuthenticationPrincipal Jwt jwt,
            @jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody
            com.example.gameflixproject.dto.ThemeRequest request) {
        return accounts.updateTheme(Long.parseLong(jwt.getSubject()), request);
    }

    @org.springframework.web.bind.annotation.PostMapping("/me/password")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt jwt,
            @jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody
            com.example.gameflixproject.dto.ChangePasswordRequest request) {
        accounts.changePassword(Long.parseLong(jwt.getSubject()), request);
    }

    @org.springframework.web.bind.annotation.PostMapping("/me/logout")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal Jwt jwt) {
        accounts.logout(Long.parseLong(jwt.getSubject()));
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing token");
        }
        final long id;
        try {
            id = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException error) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
        return users.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user"));
    }
}
