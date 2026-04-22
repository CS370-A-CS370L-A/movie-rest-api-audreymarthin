package edu.movie.whitman.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.movie.whitman.model.Movie;
import edu.movie.whitman.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllMovies_returnsList() throws Exception {
        when(movieService.getAllMovies()).thenReturn(Arrays.asList(
                new Movie(1L, "Inception", "Nolan", 2010),
                new Movie(2L, "Dune", "Villeneuve", 2021)
        ));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].title").value("Dune"));
    }

    @Test
    void getAllMovies_emptyList() throws Exception {
        when(movieService.getAllMovies()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getMovieById_found_returns200() throws Exception {
        Movie movie = new Movie(1L, "Inception", "Nolan", 2010);
        when(movieService.getMovieById(1L)).thenReturn(Optional.of(movie));

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Nolan"))
                .andExpect(jsonPath("$.releaseYear").value(2010));
    }

    @Test
    void getMovieById_notFound_returns404() throws Exception {
        when(movieService.getMovieById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/movies/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Movie with ID 99 not found"));
    }

    @Test
    void createMovie_returns201WithBody() throws Exception {
        Movie input = new Movie(null, "Inception", "Nolan", 2010);
        Movie created = new Movie(1L, "Inception", "Nolan", 2010);
        when(movieService.createMovie(any(Movie.class))).thenReturn(created);

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    void updateMovie_found_returns200() throws Exception {
        Movie updated = new Movie(1L, "Interstellar", "Nolan", 2014);
        when(movieService.updateMovie(eq(1L), any(Movie.class))).thenReturn(Optional.of(updated));

        mockMvc.perform(put("/api/movies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Interstellar"))
                .andExpect(jsonPath("$.releaseYear").value(2014));
    }

    @Test
    void updateMovie_notFound_returns404() throws Exception {
        when(movieService.updateMovie(eq(99L), any(Movie.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/movies/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Movie(null, "X", "Y", 2000))))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Movie with ID 99 not found"));
    }

    @Test
    void deleteMovie_found_returns204() throws Exception {
        when(movieService.deleteMovie(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteMovie_notFound_returns404() throws Exception {
        when(movieService.deleteMovie(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/movies/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Movie with ID 99 not found"));
    }
}
