package com.example.gameflixproject.config;

import com.example.gameflixproject.entity.*;
import com.example.gameflixproject.repository.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(20)
@ConditionalOnProperty(name = "app.catalog.seed-enabled", havingValue = "true", matchIfMissing = true)
public class RealGameSeeder implements ApplicationRunner {
    private final GameRepository games;
    private final GenreRepository genres;
    public RealGameSeeder(GameRepository games, GenreRepository genres) { this.games = games; this.genres = genres; }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) throws IOException {
        // Add missing titles to an existing catalog without changing edited records.
        try (var reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource("real-games.tsv").getInputStream(), StandardCharsets.UTF_8))) {
            for (String line : reader.lines().filter(value -> !value.isBlank() && !value.startsWith("#")).toList()) {
                String[] fields = line.split("\t", -1);
                if (fields.length != 9) throw new IllegalStateException("Invalid real-game seed row");
                if (games.findBySlug(fields[0]).isPresent()) continue;
                if (!new ClassPathResource("static" + fields[7]).exists()) {
                    throw new IllegalStateException("Bundled cover is missing for " + fields[0]);
                }
                Game game = new Game();
                game.setSlug(fields[0]); game.setTitle(fields[1]); game.setDeveloper(fields[2]);
                game.setReleaseDate(LocalDate.parse(fields[3])); game.setPlatforms(fields[4]);
                game.setDescription(fields[6]); game.setCoverPath(fields[7]); game.setStoreUrl(fields[8]);
                Set<Genre> categories = new LinkedHashSet<>();
                for (String name : fields[5].split(",")) {
                    categories.add(genres.findByName(name).orElseGet(() -> genres.save(new Genre(name))));
                }
                game.setGenres(categories); games.saveAndFlush(game);
            }
        }
    }
}
