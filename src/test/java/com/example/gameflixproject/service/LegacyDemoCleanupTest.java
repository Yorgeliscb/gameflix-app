package com.example.gameflixproject.service;

import com.example.gameflixproject.config.LegacyDemoCleanup;
import com.example.gameflixproject.entity.Game;
import com.example.gameflixproject.repository.GameRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class LegacyDemoCleanupTest {
    @Test void cleanup_ShouldRemoveOnlyRecognizedDemoRecords() {
        var games = mock(GameRepository.class);
        Game demo = new Game(); demo.setSlug("astral-frontier");
        demo.setCoverPath("/images/games/astral-frontier.svg");
        when(games.findBySlug("astral-frontier")).thenReturn(Optional.of(demo));
        new LegacyDemoCleanup(games).run(null);
        verify(games).delete(demo); verify(games).flush();
    }

    @Test void cleanup_ShouldPreserveRecordsWithAnOfficialStoreOrDifferentCover() {
        var games = mock(GameRepository.class);
        Game real = new Game(); real.setStoreUrl("https://store.steampowered.com/app/1/");
        real.setCoverPath("/images/games/astral-frontier.svg");
        Game edited = new Game(); edited.setCoverPath("/images/games/custom.jpg");
        when(games.findBySlug("astral-frontier")).thenReturn(Optional.of(real));
        when(games.findBySlug("emberfall")).thenReturn(Optional.of(edited));
        new LegacyDemoCleanup(games).run(null);
        verify(games, never()).delete(any());
    }

    @Test void cleanup_ShouldDoNothingWhenTheDemoGamesAreAlreadyGone() {
        var games = mock(GameRepository.class);
        new LegacyDemoCleanup(games).run(null);
        verify(games, never()).delete(any());
    }
}
