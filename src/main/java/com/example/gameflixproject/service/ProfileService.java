package com.example.gameflixproject.service;

import com.example.gameflixproject.dto.*;
import com.example.gameflixproject.entity.Profile;
import com.example.gameflixproject.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileService {
    private final ProfileRepository profiles;
    private final UserRepository users;
    public ProfileService(ProfileRepository profiles, UserRepository users) {
        this.profiles = profiles;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> list(long userId) {
        return profiles.findByUserIdOrderByIdAsc(userId).stream().map(ProfileResponse::from).toList();
    }

    @Transactional
    public ProfileResponse create(long userId, ProfileRequest request) {
        Profile profile = new Profile();
        profile.setUser(users.findById(userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account unavailable")));
        apply(profile, request);
        return ProfileResponse.from(profiles.save(profile));
    }

    @Transactional(readOnly = true)
    public ProfileResponse select(long userId, long profileId) {
        return ProfileResponse.from(owned(userId, profileId));
    }

    @Transactional
    public ProfileResponse update(long userId, long profileId, ProfileRequest request) {
        Profile profile = owned(userId, profileId);
        apply(profile, request);
        return ProfileResponse.from(profiles.save(profile));
    }

    @Transactional
    public void delete(long userId, long profileId) {
        profiles.delete(owned(userId, profileId));
    }

    private Profile owned(long userId, long profileId) {
        return profiles.findByIdAndUserId(profileId, userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private void apply(Profile profile, ProfileRequest request) {
        profile.setName(request.name().trim());
        profile.setAvatar(request.avatar());
    }
}
