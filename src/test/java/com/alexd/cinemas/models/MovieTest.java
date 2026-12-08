package com.alexd.cinemas.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MovieTest {
    @Test
    void should_formatTitle_when_TitleAndYear() {
        Movie movie = new Movie(0L, "You Can See Everything", 2026);
        assertEquals("You Can See Everything (2026)", movie.formattedTitle());
    }

    @Test
    void should_formatTitle_when_NoTitleAndYear() {
        Movie movie = new Movie(0L, null, 2024);
        assertEquals("No title (2024)", movie.formattedTitle());
    }

    @Test
    void should_formatTitle_when_EmptyTitleAndYear() {
        Movie movie = new Movie(0L, "", 2026);
        assertEquals("No title (2026)", movie.formattedTitle());
    }

    @Test
    void should_formatTitle_when_TitleAndNoYear() {
        Movie movie = new Movie(0L, "Primetime", -1);
        assertEquals("Primetime (-)", movie.formattedTitle());
    }
}
