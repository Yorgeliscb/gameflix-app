package com.example.gameflixproject.controller;

import com.example.gameflixproject.dto.*;
import com.example.gameflixproject.service.ProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {
    private final ProfileService profiles;
    public ProfileController(ProfileService profiles) { this.profiles = profiles; }

    @GetMapping
    public List<ProfileResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return profiles.list(id(jwt));
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProfileRequest request) {
        return profiles.create(id(jwt), request);
    }

    @PostMapping("/{profileId}/select")
    public ProfileResponse select(@AuthenticationPrincipal Jwt jwt, @PathVariable long profileId) {
        return profiles.select(id(jwt), profileId);
    }

    @PutMapping("/{profileId}")
    public ProfileResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable long profileId,
                                  @Valid @RequestBody ProfileRequest request) {
        return profiles.update(id(jwt), profileId, request);
    }

    @DeleteMapping("/{profileId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable long profileId) {
        profiles.delete(id(jwt), profileId);
    }

    private long id(Jwt jwt) { return Long.parseLong(jwt.getSubject()); }
}
