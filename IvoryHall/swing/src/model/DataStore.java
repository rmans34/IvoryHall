package model;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/** Loads and saves the CSV files. */
public class DataStore {
    private final Path folder = findFolder();
    public final ArrayList<Movie> movies = new ArrayList<>();
    public final LinkedList<String[]> bookings = new LinkedList<>();
    public final ArrayList<String[]> users = new ArrayList<>();

    /** Works whether the app is started from swing, the project folder, or the folder above. */
    private static Path findFolder() {
        for (String path : new String[]{"../data", "data", "IvoryHall/data","CineBook/data"})
            if (Files.exists(Paths.get(path, "movies.csv"))) return Paths.get(path);
        return Paths.get("data");
    }

    private List<String[]> read(String file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        List<String> lines = Files.readAllLines(folder.resolve(file));
        for (String line : lines.subList(1, lines.size())) rows.add(line.split(","));
        return rows;
    }

    public void load() throws IOException {
        for (String[] r : read("movies.csv"))
            movies.add(new Movie(Integer.parseInt(r[0]), r[1], r[2], r[3], LocalDate.parse(r[4]), Double.parseDouble(r[5])));
        for (String[] r : read("users.csv")) users.add(r);
        for (String[] r : read("bookings.csv")) bookings.add(r);
    }

    public void save() throws IOException {
        List<String> m = new ArrayList<>(List.of("id,title,description,genre,date,price"));
        for (Movie movie : movies) m.add(movie.toCsv());
        Files.write(folder.resolve("movies.csv"), m);
    }

    public void saveBookings() throws IOException {
        List<String> b = new ArrayList<>(List.of("user,movieId,seats,date,total"));
        for (String[] row : bookings) b.add(String.join(",", row));
        Files.write(folder.resolve("bookings.csv"), b);
    }
}
