package edu.university.moviecollection.dto;

import edu.university.moviecollection.entity.WatchStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovieRequest(
        @NotBlank(message = "Title cannot be empty")
        @Size(max = 255, message = "Title cannot exceed 255 characters")
        String title,

        @NotBlank(message = "Description cannot be empty")
        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @NotBlank(message = "Genre cannot be empty")
        @Size(max = 100, message = "Genre cannot exceed 100 characters")
        String genre,

        @NotNull(message = "Release year is required")
        @Min(value = 1888, message = "Release year must be at least 1888")
        @Max(value = 2100, message = "Release year cannot exceed 2100")
        Integer releaseYear,

        @NotBlank(message = "Director cannot be empty")
        @Size(max = 255, message = "Director cannot exceed 255 characters")
        String director,

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be positive")
        Integer durationMinutes,

        @NotNull(message = "Personal rating is required")
        @Min(value = 1, message = "Rating must be between 1 and 10")
        @Max(value = 10, message = "Rating must be between 1 and 10")
        Integer personalRating,

        @NotNull(message = "Watched status is required")
        WatchStatus status
) {
}
