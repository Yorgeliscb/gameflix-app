package com.example.gameflixproject.service;

import com.example.gameflixproject.entity.*;
import com.example.gameflixproject.repository.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameServiceTest {
    GameRepository games;
    GenreRepository genres;
    GameService service;
    @BeforeEach void setup() {
        games = mock(GameRepository.class); genres = mock(GenreRepository.class);
        service = new GameService(games, genres);
    }

    @Test void browse_ShouldPassSearchGenreAndPageAndReturnGameData() {
        Game game = new Game(); game.setId(1L); game.setTitle("Astral Frontier");
        game.setDescription("Demo"); game.setDeveloper("Orbit Studio"); game.setPlatforms("PC");
        game.setReleaseDate(LocalDate.of(2025,6,14)); game.setCoverPath("/images/games/astral-frontier.svg");
        game.setGenres(new LinkedHashSet<>(List.of(new Genre("RPG"), new Genre("Adventure"))));
        when(games.search(eq("Astral"), eq(2L), any())).thenAnswer(invocation ->
                new PageImpl<>(List.of(game), invocation.getArgument(2), 1));
        var result = service.browse(" Astral ", 2L, 0);
        assertEquals(1, result.totalElements());
        assertEquals("Astral Frontier", result.games().getFirst().title());
        assertEquals(List.of("Adventure", "RPG"), result.games().getFirst().genres());
        var page = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(games).search(eq("Astral"), eq(2L), page.capture());
        assertEquals(12, page.getValue().getPageSize());
    }

    @Test void browse_ShouldReturnAnEmptyResultWhenNoGamesMatch() {
        when(games.search(eq("missing"), isNull(), any())).thenReturn(Page.empty());
        assertTrue(service.browse("missing", null, 0).games().isEmpty());
    }

    @Test void browse_ShouldRejectInvalidFilters() {
        assertThrows(ResponseStatusException.class, () -> service.browse("", null, -1));
        assertThrows(ResponseStatusException.class, () -> service.browse("", -1L, 0));
        assertThrows(ResponseStatusException.class, () -> service.browse("x".repeat(151), null, 0));
        verifyNoInteractions(games);
    }

    @Test void details_ShouldReturn404ForMissingGame() {
        when(games.findById(99L)).thenReturn(Optional.empty());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.details(99L)).getStatusCode().value());
    }
}
