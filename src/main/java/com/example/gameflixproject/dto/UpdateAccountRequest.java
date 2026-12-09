package com.example.gameflixproject.dto;

import jakarta.validation.constraints.Size;

public record UpdateAccountRequest(@Size(max = 100) String firstName,
                                   @Size(max = 100) String lastName) {}
