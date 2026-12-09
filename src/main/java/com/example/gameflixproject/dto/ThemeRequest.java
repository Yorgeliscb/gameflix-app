package com.example.gameflixproject.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ThemeRequest(@NotNull @Pattern(regexp = "light|dark") String theme) {}
