package com.example.movies.moviemanagement.dto;

public record UserResponse(
        Long id,
        String username,
        String email,
        String role
) {
}
