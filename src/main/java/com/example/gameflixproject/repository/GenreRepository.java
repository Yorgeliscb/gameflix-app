package com.example.gameflixproject.repository;

import com.example.gameflixproject.entity.Genre;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    @org.springframework.data.jpa.repository.Query("select distinct genre from Game game join game.genres genre order by genre.name")
    List<Genre> findAllByOrderByNameAsc();
    Optional<Genre> findByName(String name);
}
