package edu.movie.whitman.service;

import edu.movie.whitman.model.Movie;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    private final List<Movie> movies = new ArrayList<>();
    private long nextId = 1;

    public List<Movie> getAllMovies() {
        return new ArrayList<>(movies);
    }

    public Optional<Movie> getMovieById(Long id) {
        return movies.stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    public Movie createMovie(Movie movie) {
        movie.setId(nextId++);
        movies.add(movie);
        return movie;
    }

    public Optional<Movie> updateMovie(Long id, Movie updated) {
        return getMovieById(id).map(existing -> {
            existing.setTitle(updated.getTitle());
            existing.setDirector(updated.getDirector());
            existing.setReleaseYear(updated.getReleaseYear());
            return existing;
        });
    }

    public boolean deleteMovie(Long id) {
        return movies.removeIf(m -> m.getId().equals(id));
    }
}
