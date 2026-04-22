package edu.movie.whitman.service;

import edu.movie.whitman.model.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MovieServiceTest {

    private MovieService service;

    @BeforeEach
    void setUp() {
        service = new MovieService();
    }

    @Test
    void getAllMovies_emptyInitially() {
        List<Movie> movies = service.getAllMovies();
        assertTrue(movies.isEmpty());
    }

    @Test
    void createMovie_assignsIncrementingId() {
        Movie m1 = service.createMovie(new Movie(null, "Inception", "Nolan", 2010));
        Movie m2 = service.createMovie(new Movie(null, "Dune", "Villeneuve", 2021));
        assertEquals(1L, m1.getId());
        assertEquals(2L, m2.getId());
    }

    @Test
    void createMovie_appearsInGetAll() {
        service.createMovie(new Movie(null, "Inception", "Nolan", 2010));
        assertEquals(1, service.getAllMovies().size());
    }

    @Test
    void getMovieById_found() {
        Movie created = service.createMovie(new Movie(null, "Inception", "Nolan", 2010));
        Optional<Movie> found = service.getMovieById(created.getId());
        assertTrue(found.isPresent());
        assertEquals("Inception", found.get().getTitle());
    }

    @Test
    void getMovieById_notFound() {
        Optional<Movie> found = service.getMovieById(99L);
        assertFalse(found.isPresent());
    }

    @Test
    void updateMovie_updatesAllFields() {
        Movie created = service.createMovie(new Movie(null, "Inception", "Nolan", 2010));
        Movie updated = new Movie(null, "Interstellar", "Nolan", 2014);

        Optional<Movie> result = service.updateMovie(created.getId(), updated);

        assertTrue(result.isPresent());
        assertEquals("Interstellar", result.get().getTitle());
        assertEquals("Nolan", result.get().getDirector());
        assertEquals(2014, result.get().getReleaseYear());
    }

    @Test
    void updateMovie_notFound_returnsEmpty() {
        Optional<Movie> result = service.updateMovie(99L, new Movie(null, "X", "Y", 2000));
        assertFalse(result.isPresent());
    }

    @Test
    void deleteMovie_existingId_returnsTrue() {
        Movie created = service.createMovie(new Movie(null, "Inception", "Nolan", 2010));
        boolean deleted = service.deleteMovie(created.getId());
        assertTrue(deleted);
        assertTrue(service.getAllMovies().isEmpty());
    }

    @Test
    void deleteMovie_missingId_returnsFalse() {
        boolean deleted = service.deleteMovie(99L);
        assertFalse(deleted);
    }

    @Test
    void getAllMovies_returnsDefensiveCopy() {
        service.createMovie(new Movie(null, "Inception", "Nolan", 2010));
        List<Movie> list = service.getAllMovies();
        list.clear();
        assertEquals(1, service.getAllMovies().size());
    }
}
