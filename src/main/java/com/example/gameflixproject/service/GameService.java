package com.example.gameflixproject.service;

import com.example.gameflixproject.dto.*;
import com.example.gameflixproject.repository.*;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class GameService {
    private final GameRepository games;
    private final GenreRepository genres;
    public GameService(GameRepository games, GenreRepository genres) { this.games = games; this.genres = genres; }

    public CatalogResponse browse(String search, Long genreId, int page) {
        if (page < 0 || page > 10000 || search == null || search.length() > 150 || (genreId != null && genreId < 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid catalog filters");
        }
        var result = games.search(search.trim(), genreId, PageRequest.of(page, 12, Sort.by("title").ascending().and(Sort.by("id"))));
        return new CatalogResponse(result.getContent().stream().map(GameResponse::from).toList(),
                result.getTotalElements(), result.getTotalPages(), result.getNumber());
    }

    public GameResponse details(long id) {
        return games.findById(id).map(GameResponse::from).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));
    }

    public List<GenreOption> genres() {
        return genres.findAllByOrderByNameAsc().stream().map(g -> new GenreOption(g.getId(), g.getName())).toList();
    }

    public record GenreOption(Long id, String name) {}
}
