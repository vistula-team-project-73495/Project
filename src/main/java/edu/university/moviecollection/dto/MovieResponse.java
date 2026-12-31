package edu.university.moviecollection.dto;

import edu.university.moviecollection.entity.Movie;
import edu.university.moviecollection.entity.WatchStatus;

import java.time.LocalDate;

public record MovieResponse(
        Long id,
        String title,
        String description,
        String genre,
        Integer releaseYear,
        String director,
        Integer durationMinutes,
        Integer personalRating,
        WatchStatus status,
        LocalDate dateAdded
) {
    public static MovieResponse fromEntity(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getGenre(),
                movie.getReleaseYear(),
                movie.getDirector(),
                movie.getDurationMinutes(),
                movie.getPersonalRating(),
                movie.getStatus(),
                movie.getDateAdded()
        );
    }
}
