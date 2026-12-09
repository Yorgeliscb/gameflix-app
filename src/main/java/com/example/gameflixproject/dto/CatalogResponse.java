package com.example.gameflixproject.dto;

import java.util.List;

public record CatalogResponse(List<GameResponse> games, long totalElements, int totalPages, int page) {}
