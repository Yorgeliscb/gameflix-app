package com.example.gameflixproject.service;

import com.example.gameflixproject.entity.*;
import com.example.gameflixproject.repository.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

/** Requires the configured MySQL instance; run explicitly with -Dtest=CatalogDatabaseIT. */
@SpringBootTest
@Transactional
class CatalogDatabaseIT {
    @Autowired GameRepository games;
    @Autowired GenreRepository genres;
    @Autowired GameService service;

    @Test void mysql_ShouldPersistMultipleGenresAndFilterWithoutDuplicateGames() {
        String suffix = UUID.randomUUID().toString();
        Genre one = genres.save(new Genre("TestA-" + suffix));
        Genre two = genres.save(new Genre("TestB-" + suffix));
        Game game = new Game(); game.setSlug("test-" + suffix); game.setTitle("Probe " + suffix);
        game.setDescription("Temporary transactional integration test"); game.setDeveloper("Test");
        game.setPlatforms("PC"); game.setReleaseDate(LocalDate.of(2025,1,1));
        game.setCoverPath("/images/games/fallback.svg"); game.setGenres(new LinkedHashSet<>(List.of(one,two)));
        game = games.saveAndFlush(game);
        var found = service.browse(suffix, one.getId(), 0);
        assertEquals(1, found.totalElements()); assertEquals(2, found.games().getFirst().genres().size());
        assertEquals(game.getId(), found.games().getFirst().id());
        assertEquals(1, service.browse(suffix.toUpperCase(), two.getId(), 0).totalElements());
        assertTrue(service.browse("no-match-" + suffix, null, 0).games().isEmpty());
    }
}
