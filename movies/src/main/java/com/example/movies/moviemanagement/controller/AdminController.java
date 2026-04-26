package com.example.movies.moviemanagement.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.movies.moviemanagement.repository.MovieRepository;
import com.example.movies.moviemanagement.repository.ReviewRepository;
import com.example.movies.moviemanagement.repository.UserRepository;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    public AdminController(MovieRepository movieRepository, UserRepository userRepository, ReviewRepository reviewRepository) {
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of(
                "totalMovies", movieRepository.count(),
                "totalUsers", userRepository.count(),
                "totalReviews", reviewRepository.count(),
                "avgRating", reviewRepository.findAll().stream().mapToInt(r -> r.getRating()).average().orElse(0.0));
    }

    @GetMapping("/activity")
    public List<Map<String, String>> activity() {
        return List.of(
                Map.of("type", "system", "message", "Admin activity endpoint is active"),
                Map.of("type", "security", "message", "RBAC checks are enforced with @PreAuthorize"));
    }
}
