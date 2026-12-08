package com.alexd.cinemas.models;

public record Movie(Long id, String title, int released) {
    public String formattedTitle() {
        String ftitle = (title == null || title == "") ? "No title" : title;
        String freleased = released < 0 ? "-" : String.valueOf(released);
        return "%s (%s)".formatted(ftitle, freleased);
    }
}
