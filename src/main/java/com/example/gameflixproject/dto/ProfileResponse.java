package com.example.gameflixproject.dto;

import com.example.gameflixproject.entity.Profile;

public record ProfileResponse(Long id, String name, String avatar) {
    public static ProfileResponse from(Profile profile) {
        return new ProfileResponse(profile.getId(), profile.getName(), profile.getAvatar());
    }
}
