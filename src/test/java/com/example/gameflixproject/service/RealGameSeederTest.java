package com.example.gameflixproject.service;

import com.example.gameflixproject.config.RealGameSeeder;
import com.example.gameflixproject.entity.*;
import com.example.gameflixproject.repository.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RealGameSeederTest {
    @Test void realGames_ShouldBeAddedOnceWithExistingCoversAndStoreLinks() throws Exception {
        var games = mock(GameRepository.class); var genres = mock(GenreRepository.class);
        Map<String, Game> stored = new HashMap<>();
        when(games.findBySlug(anyString())).thenAnswer(call -> Optional.ofNullable(stored.get(call.getArgument(0))));
        when(games.saveAndFlush(any())).thenAnswer(call -> {
            Game game = call.getArgument(0); stored.put(game.getSlug(), game); return game;
        });
        when(genres.save(any())).thenAnswer(call -> call.getArgument(0));
        var loader = new RealGameSeeder(games, genres);
        loader.run(null); loader.run(null);
        assertEquals(11, stored.size());
        verify(games, times(11)).saveAndFlush(any());
        for (Game game : stored.values()) {
            assertTrue(game.getStoreUrl().startsWith("https://"));
            assertTrue(new ClassPathResource("static" + game.getCoverPath()).exists());
            assertFalse(com.example.gameflixproject.dto.GameResponse.from(game).demo());
        }
        assertEquals("Monster Hunter: World", stored.get("monster-hunter-world").getTitle());
        assertEquals("Minecraft", stored.get("minecraft").getTitle());
    }

    @Test void realGames_ShouldPreserveExistingRecords() throws Exception {
        var games = mock(GameRepository.class); var genres = mock(GenreRepository.class);
        when(games.findBySlug(anyString())).thenReturn(Optional.of(new Game()));
        new RealGameSeeder(games, genres).run(null);
        verify(games, never()).saveAndFlush(any()); verifyNoInteractions(genres);
    }
}
