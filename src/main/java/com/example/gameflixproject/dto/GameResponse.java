package com.example.gameflixproject.dto;

import com.example.gameflixproject.entity.*;
import java.time.LocalDate;
import java.util.List;

public record GameResponse(Long id, String title, String description, String developer,
        String platforms, LocalDate releaseDate, String coverPath, List<String> genres,
        String storeUrl, boolean demo) {
    public static GameResponse from(Game game) {
        return new GameResponse(game.getId(), game.getTitle(), game.getDescription(), game.getDeveloper(),
                game.getPlatforms(), game.getReleaseDate(), game.getCoverPath(),
                game.getGenres().stream().map(Genre::getName).sorted().toList(),
                game.getStoreUrl(), game.getStoreUrl() == null);
    }
}
