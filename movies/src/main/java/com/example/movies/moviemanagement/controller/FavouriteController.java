package com.example.movies.moviemanagement.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.movies.moviemanagement.dto.FavouriteUserResponse;
import com.example.movies.moviemanagement.dto.MovieDto;
import com.example.movies.moviemanagement.entity.Favorite;
import com.example.movies.moviemanagement.entity.Movie;
import com.example.movies.moviemanagement.entity.User;
import com.example.movies.moviemanagement.mapper.MovieMapper;
import com.example.movies.moviemanagement.repository.FavoriteRepository;
import com.example.movies.moviemanagement.repository.MovieRepository;
import com.example.movies.moviemanagement.repository.UserRepository;

@RestController
@RequestMapping("/api/favourites")
public class FavouriteController {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    public FavouriteController(
            FavoriteRepository favoriteRepository,
            UserRepository userRepository,
            MovieRepository movieRepository,
            MovieMapper movieMapper) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
        this.movieMapper = movieMapper;
    }

    @GetMapping
    public List<MovieDto> getAll(Principal principal) {
        Long userId = currentUser(principal).getId();
        return favoriteRepository.findByUserId(userId).stream()
                .map(Favorite::getMovie)
                .map(movieMapper::toDTO)
                .toList();
    }

    @PostMapping("/{movieId}")
    public ResponseEntity<Map<String, String>> add(@PathVariable Long movieId, Principal principal) {
        User user = currentUser(principal);
        if (user.getRole().name().equals("ADMIN")) {
            throw new IllegalArgumentException("Admin cannot add favourites");
        }
        Movie movie = movieRepository.findById(movieId).orElseThrow(() -> new IllegalArgumentException("Movie not found"));
        if (!favoriteRepository.existsByUserIdAndMovieId(user.getId(), movieId)) {
            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setMovie(movie);
            favoriteRepository.save(favorite);
        }
        return ResponseEntity.ok(Map.of("message", "Movie added to favourites"));
    }

    @DeleteMapping("/{movieId}")
    public ResponseEntity<Void> remove(@PathVariable Long movieId, Principal principal) {
        User user = currentUser(principal);
        if (user.getRole().name().equals("ADMIN")) {
            throw new IllegalArgumentException("Admin cannot remove favourites");
        }
        favoriteRepository.deleteByUserIdAndMovieId(user.getId(), movieId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{movieId}/check")
    public Map<String, Boolean> check(@PathVariable Long movieId, Principal principal) {
        User user = currentUser(principal);
        if (user.getRole().name().equals("ADMIN")) {
            return Map.of("isFavourite", false);
        }
        boolean isFavourite = favoriteRepository.existsByUserIdAndMovieId(user.getId(), movieId);
        return Map.of("isFavourite", isFavourite);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/movie/{movieId}/users")
    public List<FavouriteUserResponse> getUsersWhoFavouritedMovie(@PathVariable Long movieId) {
        return favoriteRepository.findFavouriteUsersByMovieId(movieId);
    }

    private User currentUser(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
