package com.example.gameflixproject.repository;

import com.example.gameflixproject.entity.Game;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface GameRepository extends JpaRepository<Game, Long> {
    java.util.Optional<Game> findBySlug(String slug);
    @Query("""
            select g from Game g
            where (:search = '' or locate(lower(:search), lower(g.title)) > 0)
            and (:genreId is null or exists
              (select genre.id from Game other join other.genres genre
               where other.id = g.id and genre.id = :genreId))
            order by case when g.storeUrl is null then 1 else 0 end, g.title, g.id
            """)
    Page<Game> search(@Param("search") String search, @Param("genreId") Long genreId, Pageable pageable);
}
