package com.alexd.cinemas.services;

import java.util.Collection;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alexd.cinemas.models.Movie;
import com.alexd.cinemas.repositories.MovieRepository;

@Service
public class MovieServiceImpl implements MovieService {
    private MovieRepository repository;

    @Autowired
    public MovieServiceImpl(MovieRepository repository) {
        this.repository = repository;
    }

    @Override
    public Collection<Movie> getMovies() {
        return repository.findAll();
    }

    @Override
    public Optional<Movie> getMovie(Long id) {
        return repository.findById(id);
    }

    @Override
    public Movie createMovie(Movie movie) {
        return repository.create(movie);
    }

    @Override
    public void deleteMovieById(Long id) {
        repository.deleteById(id);
    }
}
