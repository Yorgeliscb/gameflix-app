package com.example.gameflixproject.dto;

import jakarta.validation.constraints.*;

public record ProfileRequest(@NotBlank @Size(max = 40) String name,
        @NotNull @Pattern(regexp = "STAR|ROBOT|DRAGON|ALIEN|FOX") String avatar) {}
