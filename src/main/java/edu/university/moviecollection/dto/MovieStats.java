package edu.university.moviecollection.dto;

public record MovieStats(
        long totalMovies,
        long watchedMovies,
        long unwatchedMovies,
        double averageRating
) {
}
