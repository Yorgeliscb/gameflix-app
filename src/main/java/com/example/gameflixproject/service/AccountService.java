package com.example.gameflixproject.service;

import com.example.gameflixproject.dto.*;
import com.example.gameflixproject.entity.User;
import com.example.gameflixproject.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private final UserRepository users;
    private final PasswordEncoder passwords;

    public AccountService(UserRepository users, PasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    @Transactional
    public UserResponse update(long id, UpdateAccountRequest request) {
        User user = load(id);
        user.setFirstName(request.firstName() == null ? null : request.firstName().trim());
        user.setLastName(request.lastName() == null ? null : request.lastName().trim());
        return UserResponse.from(users.save(user));
    }

    @Transactional
    public UserResponse updateTheme(long id, ThemeRequest request) {
        User user = load(id);
        user.setTheme(request.theme());
        return UserResponse.from(users.save(user));
    }

    @Transactional
    public void changePassword(long id, ChangePasswordRequest request) {
        User user = load(id);
        if (!passwords.matches(request.currentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        if (request.newPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password exceeds bcrypt input limit");
        }
        if (passwords.matches(request.newPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a different new password");
        }
        user.setPassword(passwords.encode(request.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
        users.save(user);
    }

    @Transactional
    public void logout(long id) {
        User user = load(id);
        user.setTokenVersion(user.getTokenVersion() + 1);
        users.save(user);
    }

    private User load(long id) {
        return users.findLockedById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account unavailable"));
    }
}
