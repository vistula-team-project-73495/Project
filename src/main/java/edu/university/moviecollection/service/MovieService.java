package edu.university.moviecollection.service;

import edu.university.moviecollection.dto.MovieRequest;
import edu.university.moviecollection.dto.MovieResponse;
import edu.university.moviecollection.dto.MovieStats;
import edu.university.moviecollection.entity.Movie;
import edu.university.moviecollection.entity.WatchStatus;
import edu.university.moviecollection.exception.MovieNotFoundException;
import edu.university.moviecollection.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream().map(MovieResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        return MovieResponse.fromEntity(findMovie(id));
    }

    public MovieResponse createMovie(MovieRequest request) {
        return MovieResponse.fromEntity(movieRepository.save(toEntity(request, new Movie())));
    }

    public MovieResponse updateMovie(Long id, MovieRequest request) {
        Movie movie = findMovie(id);
        return MovieResponse.fromEntity(movieRepository.save(toEntity(request, movie)));
    }

    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new MovieNotFoundException(id);
        }
        movieRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> searchByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCaseOrderByDateAddedDesc(title).stream()
                .map(MovieResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getByGenre(String genre) {
        return movieRepository.findByGenreIgnoreCaseOrderByDateAddedDesc(genre).stream()
                .map(MovieResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getByStatus(String status) {
        WatchStatus watchStatus;
        try {
            watchStatus = WatchStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Status must be WATCHED or UNWATCHED");
        }
        return movieRepository.findByStatusOrderByDateAddedDesc(watchStatus).stream()
                .map(MovieResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public MovieStats getStats() {
        long total = movieRepository.count();
        long watched = movieRepository.countWatched();
        long unwatched = movieRepository.countUnwatched();
        double average = Math.round(movieRepository.averageRating() * 100.0) / 100.0;
        return new MovieStats(total, watched, unwatched, average);
    }

    private Movie findMovie(Long id) {
        return movieRepository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
    }

    private Movie toEntity(MovieRequest request, Movie movie) {
        movie.setTitle(request.title().trim());
        movie.setDescription(request.description().trim());
        movie.setGenre(request.genre().trim());
        movie.setReleaseYear(request.releaseYear());
        movie.setDirector(request.director().trim());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setPersonalRating(request.personalRating());
        movie.setStatus(request.status());
        return movie;
    }
}
