package edu.university.moviecollection.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.university.moviecollection.entity.WatchStatus;
import edu.university.moviecollection.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:movietestdb")
@AutoConfigureMockMvc
class MovieControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void clearCollection() {
        movieRepository.deleteAll();
    }

    @Test
    void createsMovie() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validMovie())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title", is("The Matrix")))
                .andExpect(jsonPath("$.status", is("WATCHED")));
    }

    @Test
    void getsAllMovies() throws Exception {
        createMovie("The Matrix");
        createMovie("Dune");

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getsMovieById() throws Exception {
        long id = createMovie("The Matrix");

        mockMvc.perform(get("/api/movies/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) id)))
                .andExpect(jsonPath("$.title", is("The Matrix")));
    }

    @Test
    void updatesMovie() throws Exception {
        long id = createMovie("The Matrix");
        Map<String, Object> updated = validMovie();
        updated.put("title", "The Matrix Reloaded");
        updated.put("personalRating", 8);

        mockMvc.perform(put("/api/movies/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("The Matrix Reloaded")))
                .andExpect(jsonPath("$.personalRating", is(8)));
    }

    @Test
    void deletesMovie() throws Exception {
        long id = createMovie("The Matrix");

        mockMvc.perform(delete("/api/movies/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/movies/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidMovieData() throws Exception {
        Map<String, Object> invalid = validMovie();
        invalid.put("title", " ");
        invalid.put("releaseYear", 1800);
        invalid.put("durationMinutes", 0);
        invalid.put("personalRating", 11);

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.releaseYear").exists())
                .andExpect(jsonPath("$.validationErrors.durationMinutes").exists())
                .andExpect(jsonPath("$.validationErrors.personalRating").exists());
    }

    @Test
    void searchesMoviesByTitle() throws Exception {
        createMovie("The Matrix");
        createMovie("Dune");

        mockMvc.perform(get("/api/movies/search").param("title", "matrix"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("The Matrix")));
    }

    @Test
    void getsDashboardStatistics() throws Exception {
        createMovie("The Matrix", WatchStatus.WATCHED, 9);
        createMovie("Dune", WatchStatus.UNWATCHED, 7);

        mockMvc.perform(get("/api/movies/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMovies", is(2)))
                .andExpect(jsonPath("$.watchedMovies", is(1)))
                .andExpect(jsonPath("$.unwatchedMovies", is(1)))
                .andExpect(jsonPath("$.averageRating", is(8.0)));
    }

    private long createMovie(String title) throws Exception {
        return createMovie(title, WatchStatus.WATCHED, 9);
    }

    private long createMovie(String title, WatchStatus status, int rating) throws Exception {
        Map<String, Object> movie = validMovie();
        movie.put("title", title);
        movie.put("status", status.name());
        movie.put("personalRating", rating);
        String response = mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movie)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private Map<String, Object> validMovie() {
        return new java.util.HashMap<>(Map.of(
                "title", "The Matrix",
                "description", "A hacker discovers the nature of reality.",
                "genre", "Science Fiction",
                "releaseYear", 1999,
                "director", "Lana Wachowski",
                "durationMinutes", 136,
                "personalRating", 9,
                "status", "WATCHED"
        ));
    }
}
