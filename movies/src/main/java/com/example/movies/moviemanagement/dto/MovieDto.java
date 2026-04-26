package com.example.movies.moviemanagement.dto;

import com.example.movies.moviemanagement.entity.Movie;

public class MovieDto {
    private Long id;
    private String title;
    private String description;
    private String releaseDate;
    private String genre;
    private Double rating;
    private String duration;
    private String director;

    public MovieDto() {
    }

    public MovieDto(Long id, String title, String description, String releaseDate, String genre, Double rating, String duration, String director) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.releaseDate = releaseDate;
        this.genre = genre;
        this.rating = rating;
        this.duration = duration;
        this.director = director;
    }

    public static MovieDto toMovie(Movie entity) {
        return new MovieDto(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getReleaseDate(),
                entity.getGenre(),
                entity.getRating(),
                entity.getDuration(),
                entity.getDirector());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }
}