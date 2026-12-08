package com.alexd.cinemas.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.alexd.cinemas.models.Movie;
import com.alexd.cinemas.services.MovieService;

@SpringBootTest
@AutoConfigureMockMvc
class MoviesControllerTest {
    private static String URL = "/movies";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    MovieService service;

    @Test
    @WithMockUser(roles = "USER")
    void shouldDisplayTitle() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Our Movie Selection")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldListMovies() throws Exception {
        Collection<Movie> movies = List.of(new Movie(1L, "Blade Runner", 1982), new Movie(2L, "The Matrix", 1999));
        when(this.service.getMovies()).thenReturn(movies);

        mvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Blade Runner")))
                .andExpect(content().string(containsString("The Matrix")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldDisplayNoneAvailable() throws Exception {
        Collection<Movie> movies = List.of();
        when(this.service.getMovies()).thenReturn(movies);

        mvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(content().string(containsString("No movies on display at the moment.")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldViewDetails() throws Exception {
        Movie movie = new Movie(1L, "The Terminator", 1984);
        when(this.service.getMovie(1L)).thenReturn(Optional.of(movie));

        mvc.perform(get(URL + "/1")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Movie Details")))
                .andExpect(content().string(containsString("The Terminator")))
                .andExpect(content().string(containsString("Released")))
                .andExpect(content().string(containsString("1984")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldInformMovieNotfound() throws Exception {
        when(this.service.getMovie(1L)).thenReturn(Optional.empty());
        mvc.perform(get(URL + "/1")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Movie Details")))
                .andExpect(content().string(containsString("Movie not available")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldPresentNewMovieForm() throws Exception {
        mvc.perform(get("/movies/new")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Add movie")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateMovie() throws Exception {

        when(this.service.createMovie(any(Movie.class))).thenReturn(new Movie(7L,
                "A Movie", 2024));

        mvc.perform(post("/movies")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("title", "A Movie")
                .param("released", "2024"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/movies/7")); // 7 is coming from the return movie id
        // Captor captures the parameters used to verify later.
        ArgumentCaptor<Movie> captor = ArgumentCaptor.forClass(Movie.class);
        verify(this.service, times(1)).createMovie(captor.capture());
        assertEquals("A Movie", captor.getValue().title());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDelete() throws Exception {
        mvc.perform(delete("/movies/1")).andExpect(status().is3xxRedirection());
        verify(this.service, times(1)).deleteMovieById(1L);
    }
}
