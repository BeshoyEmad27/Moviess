package com.example.movies.moviemanagement.dto;

public record ReviewResponse(
        Long id,
        Long movieId,
        String movieTitle,
        Long userId,
        String username,
        int rating,
        String text,
        String status
) {
}
