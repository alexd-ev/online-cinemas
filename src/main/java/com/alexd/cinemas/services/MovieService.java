package com.alexd.cinemas.services;

import java.util.Collection;
import java.util.Optional;

import com.alexd.cinemas.models.Movie;

public interface MovieService {
    public Collection<Movie> getMovies();

    public Optional<Movie> getMovie(Long id);

    public Movie createMovie(Movie movie);

    public void deleteMovieById(Long id);
}
