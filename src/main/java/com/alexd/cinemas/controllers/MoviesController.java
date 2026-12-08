package com.alexd.cinemas.controllers;

import java.util.Collection;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.alexd.cinemas.models.Movie;
import com.alexd.cinemas.services.MovieService;

@Controller
@RequestMapping("/movies")
public class MoviesController {
    private MovieService service;

    @Autowired
    public MoviesController(MovieService service) {
        this.service = service;
    }

    @GetMapping
    public String all(Model model) {
        Collection<Movie> movies = service.getMovies();
        model.addAttribute("movies", movies);
        return "movies/list.html";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Optional<Movie> movie = this.service.getMovie(id);
        model.addAttribute("movie", movie);
        return "movies/view.html";
    }

    @GetMapping("/new")
    public String newMovie(Model model) {
        model.addAttribute("movie", new Movie(0L, "", 2000));
        return "movies/new.html";
    }

    @PostMapping
    public String create(@ModelAttribute Movie movie) {
        movie = this.service.createMovie(movie);
        return "redirect:/movies/" + movie.id();
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        this.service.deleteMovieById(id);
        return "redirect:/movies";
    }
}
