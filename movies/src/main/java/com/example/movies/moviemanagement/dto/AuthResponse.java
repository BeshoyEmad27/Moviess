package com.example.movies.moviemanagement.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
