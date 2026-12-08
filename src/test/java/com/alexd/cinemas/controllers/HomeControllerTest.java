package com.alexd.cinemas.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

class HomeControllerTest {
    @Test
    void index_should_addMessageAndDateAndReturnWelcomeView() {
        Model model = new ExtendedModelMap();

        String view = new HomeController().index(model);

        assertEquals("welcome/index.html", view);
        assertEquals("Best selection of movies always!", model.getAttribute("message"));
        assertNotNull(model.getAttribute("today"));
    }
}
