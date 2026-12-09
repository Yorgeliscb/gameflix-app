package com.example.gameflixproject.config;

import com.example.gameflixproject.repository.GameRepository;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Removes only the original fictional records from older GameFlix databases. */
@Component
@Order(5)
public class LegacyDemoCleanup implements ApplicationRunner {
    private static final List<String> SLUGS = List.of(
            "astral-frontier", "emberfall", "neon-apex", "moss-and-moon", "iron-tactics", "tidal-echoes",
            "summit-league", "clockwork-garden", "shadow-district", "starlight-farm", "kingdom-of-ash", "pixel-odyssey");
    private final GameRepository games;
    public LegacyDemoCleanup(GameRepository games) { this.games = games; }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        for (String slug : SLUGS) {
            games.findBySlug(slug).filter(game -> game.getStoreUrl() == null
                    && ("/images/games/" + slug + ".svg").equals(game.getCoverPath())).ifPresent(games::delete);
        }
        // JPA removes each game's join-table links; real games and their genres are retained.
        games.flush();
    }
}
