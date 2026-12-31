package model;

import java.time.LocalDate;

public class Movie {
    public final int id;
    public final String title, description, genre;
    public final LocalDate date;
    public final double price;

    public Movie(int id, String title, String description, String genre, LocalDate date, double price) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.date = date;
        this.price = price;
    }

    public String toCsv() {
        return id + "," + title + "," + description + "," + genre + "," + date + "," + price;
    }
}
