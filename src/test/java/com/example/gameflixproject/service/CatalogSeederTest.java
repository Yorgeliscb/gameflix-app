package com.example.gameflixproject.service;

import com.example.gameflixproject.config.CatalogSeeder;
import com.example.gameflixproject.entity.*;
import com.example.gameflixproject.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogSeederTest {
    @Test void seed_ShouldAddTwelveGamesWithLocalCoversAndGenres() throws Exception {
        var games = mock(GameRepository.class); var genres = mock(GenreRepository.class);
        when(genres.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        new CatalogSeeder(games, genres).run(null);
        var captured = org.mockito.ArgumentCaptor.forClass(Game.class);
        verify(games, times(12)).save(captured.capture());
        for (Game game : captured.getAllValues()) {
            assertTrue(new ClassPathResource("static" + game.getCoverPath()).exists());
            assertFalse(game.getGenres().isEmpty());
            assertTrue(game.getDescription().toLowerCase().contains("demo"));
        }
    }

    @Test void seed_ShouldLeaveExistingCatalogUntouched() throws Exception {
        var games = mock(GameRepository.class); var genres = mock(GenreRepository.class);
        when(games.count()).thenReturn(1L);
        new CatalogSeeder(games, genres).run(null);
        verify(games, never()).save(any()); verifyNoInteractions(genres);
    }
}
