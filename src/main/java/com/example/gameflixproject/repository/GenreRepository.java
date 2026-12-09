package com.example.gameflixproject.repository;

import com.example.gameflixproject.entity.Genre;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    List<Genre> findAllByOrderByNameAsc();
    Optional<Genre> findByName(String name);
}
