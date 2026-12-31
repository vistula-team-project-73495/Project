package edu.university.moviecollection.controller;

import edu.university.moviecollection.dto.MovieRequest;
import edu.university.moviecollection.dto.MovieResponse;
import edu.university.moviecollection.dto.MovieStats;
import edu.university.moviecollection.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public List<MovieResponse> getAll() {
        return movieService.getAllMovies();
    }

    @GetMapping("/{id}")
    public MovieResponse getById(@PathVariable Long id) {
        return movieService.getMovieById(id);
    }

    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.createMovie(request));
    }

    @PutMapping("/{id}")
    public MovieResponse update(@PathVariable Long id, @Valid @RequestBody MovieRequest request) {
        return movieService.updateMovie(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<MovieResponse> search(@RequestParam String title) {
        return movieService.searchByTitle(title);
    }

    @GetMapping("/genre/{genre}")
    public List<MovieResponse> byGenre(@PathVariable String genre) {
        return movieService.getByGenre(genre);
    }

    @GetMapping("/status/{status}")
    public List<MovieResponse> byStatus(@PathVariable String status) {
        return movieService.getByStatus(status);
    }

    @GetMapping("/stats")
    public MovieStats stats() {
        return movieService.getStats();
    }
}
