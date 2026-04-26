package com.example.movies.moviemanagement.mapper;
import org.springframework.stereotype.Component;

import com.example.movies.moviemanagement.dto.MovieDto;
import com.example.movies.moviemanagement.entity.Movie;


@Component
public class MovieMapper {
    public MovieDto toDTO(Movie movie) {
        return new MovieDto(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getReleaseDate(),
                movie.getGenre(),
                movie.getRating(),
                movie.getDuration(),
                movie.getDirector());
    }

    public Movie toEntity(MovieDto dto) {
        Movie movie = new Movie();
        movie.setTitle(dto.getTitle());
        movie.setDescription(dto.getDescription());
        movie.setReleaseDate(dto.getReleaseDate());
        movie.setGenre(dto.getGenre());
        movie.setRating(dto.getRating());
        movie.setDuration(dto.getDuration());
        movie.setDirector(dto.getDirector());
        return movie;
    }
}
