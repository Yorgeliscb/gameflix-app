package com.example.gameflixproject.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "games", uniqueConstraints = @UniqueConstraint(name = "uk_games_slug", columnNames = "slug"))
public class Game {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String slug;
    @Column(nullable = false, length = 150)
    private String title;
    @Column(nullable = false, length = 3000)
    private String description;
    @Column(nullable = false, length = 150)
    private String developer;
    @Column(nullable = false, length = 150)
    private String platforms;
    @Column(nullable = false)
    private LocalDate releaseDate;
    @Column(nullable = false, length = 255)
    private String coverPath;
    @Column(length = 512)
    private String storeUrl;
    @ManyToMany
    @JoinTable(name = "game_genres", joinColumns = @JoinColumn(name = "game_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id"),
            uniqueConstraints = @UniqueConstraint(name = "uk_game_genre", columnNames = {"game_id", "genre_id"}))
    @org.hibernate.annotations.BatchSize(size = 32)
    private Set<Genre> genres = new LinkedHashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDeveloper() { return developer; }
    public void setDeveloper(String developer) { this.developer = developer; }
    public String getPlatforms() { return platforms; }
    public void setPlatforms(String platforms) { this.platforms = platforms; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public String getCoverPath() { return coverPath; }
    public void setCoverPath(String coverPath) { this.coverPath = coverPath; }
    public String getStoreUrl() { return storeUrl; }
    public void setStoreUrl(String storeUrl) { this.storeUrl = storeUrl; }
    public Set<Genre> getGenres() { return genres; }
    public void setGenres(Set<Genre> genres) { this.genres = genres; }
}
