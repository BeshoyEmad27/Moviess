package com.example.movies.moviemanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.movies.moviemanagement.dto.FavouriteUserResponse;
import com.example.movies.moviemanagement.entity.Favorite;


public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserId(Long userId);
    List<Favorite> findByMovieId(Long movieId);
    boolean existsByUserIdAndMovieId(Long userId, Long movieId);
    void deleteByUserIdAndMovieId(Long userId, Long movieId);

    @Query("""
            select new com.example.movies.moviemanagement.dto.FavouriteUserResponse(u.id, u.username, u.email)
            from Favorite f
            join f.user u
            where f.movie.id = :movieId
            """)
    List<FavouriteUserResponse> findFavouriteUsersByMovieId(@Param("movieId") Long movieId);
}