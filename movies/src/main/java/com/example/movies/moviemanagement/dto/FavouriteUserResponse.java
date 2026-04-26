package com.example.movies.moviemanagement.dto;

public record FavouriteUserResponse(
        Long userId,
        String username,
        String email
) {
}
