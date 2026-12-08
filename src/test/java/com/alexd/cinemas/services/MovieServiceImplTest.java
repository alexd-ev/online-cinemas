package com.alexd.cinemas.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.alexd.cinemas.models.Movie;
import com.alexd.cinemas.repositories.MovieRepository;

@ExtendWith(MockitoExtension.class)
class MovieServiceImplTest {
    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieServiceImpl service;

    @Test
    void getMovies_should_returnAllMoviesFromRepository() {
        List<Movie> movies = List.of(new Movie(1L, "Blade Runner", 1982));
        when(repository.findAll()).thenReturn(movies);

        assertEquals(movies, service.getMovies());
    }

    @Test
    void getMovie_should_returnMovieFromRepository() {
        Optional<Movie> movie = Optional.of(new Movie(1L, "Blade Runner", 1982));
        when(repository.findById(1L)).thenReturn(movie);

        assertSame(movie, service.getMovie(1L));
    }

    @Test
    void createMovie_should_returnCreatedMovieFromRepository() {
        Movie movie = new Movie(0L, "Blade Runner", 1982);
        Movie created = new Movie(7L, "Blade Runner", 1982);
        when(repository.create(movie)).thenReturn(created);

        assertSame(created, service.createMovie(movie));
    }

    @Test
    void deleteMovieById_should_delegateToRepository() {
        service.deleteMovieById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void getMovie_should_returnEmptyOptional_when_movieDoesNotExist() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertTrue(service.getMovie(1L).isEmpty());
    }
}
