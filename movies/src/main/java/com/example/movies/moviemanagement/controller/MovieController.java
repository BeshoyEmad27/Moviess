package com.example.movies.moviemanagement.controller;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.movies.moviemanagement.dto.MovieDto;
import com.example.movies.moviemanagement.entity.Movie;
import com.example.movies.moviemanagement.mapper.MovieMapper;
import com.example.movies.moviemanagement.repository.MovieRepository;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    public MovieController(MovieRepository movieRepository, MovieMapper movieMapper) {
        this.movieRepository = movieRepository;
        this.movieMapper = movieMapper;
    }

    @GetMapping
    public List<MovieDto> getAll() {
        return movieRepository.findAll().stream().map(movieMapper::toDTO).toList();
    }

    @GetMapping("/{id}")
    public MovieDto getById(@PathVariable Long id) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Movie not found"));
        return movieMapper.toDTO(movie);
    }

    @GetMapping("/search")
    public List<MovieDto> search(@RequestParam String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title).stream().map(movieMapper::toDTO).toList();
    }


    @GetMapping("/genres")
    public Set<String> getGenres() {
        return movieRepository.findAll().stream()
                .map(Movie::getGenre)
                .filter(g -> g != null && !g.isBlank())
                .collect(TreeSet::new, Set::add, Set::addAll);
    }

    // SRP/SOLID: authorization rule stays at endpoint boundary.
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MovieDto> create(@RequestBody MovieDto request) {
        Movie saved = movieRepository.save(movieMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(movieMapper.toDTO(saved));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public MovieDto update(@PathVariable Long id, @RequestBody MovieDto request) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Movie not found"));
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setGenre(request.getGenre());
        movie.setRating(request.getRating());
        movie.setDuration(request.getDuration());
        movie.setDirector(request.getDirector());
        return movieMapper.toDTO(movieRepository.save(movie));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!movieRepository.existsById(id)) {
            throw new IllegalArgumentException("Movie not found");
        }
        movieRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
