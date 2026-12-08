package com.alexd.cinemas.repositories;

import java.util.List;
import java.util.Optional;
import com.alexd.cinemas.models.Movie;

public interface MovieRepository {
    public List<Movie> findAll();

    public Optional<Movie> findById(Long id);

    public Movie create(Movie movie);

    public void deleteById(Long id);
}
