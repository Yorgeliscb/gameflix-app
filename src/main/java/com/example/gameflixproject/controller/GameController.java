package com.example.gameflixproject.controller;

import com.example.gameflixproject.dto.*;
import com.example.gameflixproject.service.*;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles/{profileId}/catalog")
public class GameController {
    private final GameService games;
    private final ProfileService profiles;
    public GameController(GameService games, ProfileService profiles) { this.games = games; this.profiles = profiles; }

    @GetMapping
    public CatalogResponse browse(@AuthenticationPrincipal Jwt jwt, @PathVariable long profileId,
            @RequestParam(defaultValue = "") String search, @RequestParam(required = false) Long genreId,
            @RequestParam(defaultValue = "0") int page) {
        profiles.select(Long.parseLong(jwt.getSubject()), profileId);
        return games.browse(search, genreId, page);
    }

    @GetMapping("/genres")
    public List<GameService.GenreOption> genres(@AuthenticationPrincipal Jwt jwt, @PathVariable long profileId) {
        profiles.select(Long.parseLong(jwt.getSubject()), profileId);
        return games.genres();
    }

    @GetMapping("/{gameId}")
    public GameResponse details(@AuthenticationPrincipal Jwt jwt, @PathVariable long profileId, @PathVariable long gameId) {
        profiles.select(Long.parseLong(jwt.getSubject()), profileId);
        return games.details(gameId);
    }
}
