package com.alexd.cinemas.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Optional;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.alexd.cinemas.models.Movie;

@SpringBootTest
class MovieRepositoryImplTest {
    @Autowired
    private Flyway flyway;

    @Autowired
    DataSource source;

    MovieRepository repo;

    @BeforeEach
    void setUp() {
        flyway.migrate();
        repo = new MovieRepositoryImpl(source);
    }

    @AfterEach
    void tearDown() {
        flyway.clean();
    }

    @Test
    void findAll_should_haveDefaultValues_when_starts() {
        var movies = repo.findAll();
        assertEquals(6, movies.size());
    }

    @Test
    void findById_should_returnMovie_when_notAvailable() {
        // Comes form default values in V1__insert_movies.sql
        Movie movie = this.repo.findById(2L).get();
        assertNotNull(movie);
        assertEquals("The Matrix", movie.title());
    }

    @Test
    void findById_should_returnEmptyOptional_when_notAvailable() {
        // Comes form default values in V1__insert_movies.sql
        Optional<Movie> optional = this.repo.findById(10L);
        assertFalse(optional.isPresent());
    }

    @Test
    void create_should_addNewMoviesToDB() {
        assertEquals(6, this.repo.findAll().size());
        Movie movie = this.repo.create(new Movie(-1L, "Harry Potter", 2001));

        assertEquals(7, this.repo.findAll().size());
        assertEquals(7, movie.id());
        assertEquals("Harry Potter", movie.title());

        Movie movie2 = this.repo.findById(7L).get();
        assertEquals("Harry Potter", movie2.title());
    }

    @Test
    void delete_should_removeMoviesFromDB() {
        assertEquals(6, this.repo.findAll().size());
        this.repo.deleteById(6L);
        assertEquals(5, this.repo.findAll().size());
    }
}
