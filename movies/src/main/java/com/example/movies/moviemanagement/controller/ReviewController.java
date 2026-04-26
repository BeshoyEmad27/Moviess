package com.example.movies.moviemanagement.controller;

import java.security.Principal;
import java.util.List;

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
import org.springframework.web.bind.annotation.RestController;

import com.example.movies.moviemanagement.dto.ReviewResponse;
import com.example.movies.moviemanagement.entity.Movie;
import com.example.movies.moviemanagement.entity.Review;
import com.example.movies.moviemanagement.entity.User;
import com.example.movies.moviemanagement.repository.MovieRepository;
import com.example.movies.moviemanagement.repository.ReviewRepository;
import com.example.movies.moviemanagement.repository.UserRepository;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;

    public ReviewController(ReviewRepository reviewRepository, UserRepository userRepository, MovieRepository movieRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
    }

    @GetMapping("/movie/{movieId}")
    public List<ReviewResponse> getByMovie(@PathVariable Long movieId) {
        return reviewRepository.findByMovieId(movieId).stream().map(this::toResponse).toList();
    }

    @GetMapping("/user/{userId}")
    public List<ReviewResponse> getByUser(@PathVariable Long userId, Principal principal) {
        User requester = currentUser(principal);
        if (!requester.getId().equals(userId) && requester.getRole().name().equals("USER")) {
            throw new IllegalArgumentException("You can only view your own reviews");
        }
        return reviewRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<ReviewResponse> getAll() {
        return reviewRepository.findAll().stream().map(this::toResponse).toList();
    }

    @PostMapping("/{movieId}")
    public ResponseEntity<ReviewResponse> create(@PathVariable Long movieId, @RequestBody ReviewRequest request, Principal principal) {
        Movie movie = movieRepository.findById(movieId).orElseThrow(() -> new IllegalArgumentException("Movie not found"));
        User requester = currentUser(principal);
        if (requester.getRole().name().equals("ADMIN")) {
            throw new IllegalArgumentException("Admin cannot add reviews");
        }
        Review review = new Review();
        review.setMovie(movie);
        review.setUser(requester);
        review.setRating(request.rating());
        review.setContent(request.text());
        review.setStatus("published");
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(reviewRepository.save(review)));
    }

    @PutMapping("/{reviewId}")
    public ReviewResponse update(@PathVariable Long reviewId, @RequestBody ReviewRequest request, Principal principal) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new IllegalArgumentException("Review not found"));
        User requester = currentUser(principal);
        if (requester.getRole().name().equals("ADMIN")) {
            throw new IllegalArgumentException("Admin can only view or delete reviews");
        }
        if (!review.getUser().getId().equals(requester.getId()) && requester.getRole().name().equals("USER")) {
            throw new IllegalArgumentException("You can only edit your own reviews");
        }
        review.setRating(request.rating());
        review.setContent(request.text());
        review.setStatus("published");
        return toResponse(reviewRepository.save(review));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable Long reviewId, Principal principal) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new IllegalArgumentException("Review not found"));
        User requester = currentUser(principal);
        if (!review.getUser().getId().equals(requester.getId()) && requester.getRole().name().equals("USER")) {
            throw new IllegalArgumentException("You can only delete your own reviews");
        }
        reviewRepository.delete(review);
        return ResponseEntity.noContent().build();
    }

    private User currentUser(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public record ReviewRequest(int rating, String text) {
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getMovie().getId(),
                review.getMovie().getTitle(),
                review.getUser().getId(),
                review.getUser().getUsername(),
                review.getRating(),
                review.getContent(),
                review.getStatus());
    }
}
