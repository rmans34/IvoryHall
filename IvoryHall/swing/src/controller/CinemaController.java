package controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import javax.swing.*;
import model.*;
import view.AdminBookingsDialog;
import view.BookingDialog;
import view.CinemaView;
import view.LoginDialog;
import view.Theme;

public class CinemaController {
    private final CinemaView view;
    private final DataStore data = new DataStore();
    private String user;
    private boolean isAdmin;
    private boolean ascending = true;
    private final List<String[]> sessionBookingRows = new ArrayList<>();

    public CinemaController(CinemaView view) { this.view = view; }

    public void start() {
        try { data.load(); }
        catch (IOException e) { error("Could not read the data folder: " + e.getMessage()); return; }
        view.switchToAdminItem.addActionListener(e -> switchToAdmin());
        view.logoutItem.addActionListener(e -> logout());
        if (!login(false)) System.exit(0);
        view.find.addActionListener(e -> linearSearch());
        view.exact.addActionListener(e -> binarySearch());
        view.byPrice.addActionListener(e -> sort(Comparator.comparingDouble(m -> m.price), "price"));
        view.byDate.addActionListener(e -> sort(Comparator.comparing(m -> m.date), "date"));
        view.book.addActionListener(e -> book());
        view.editBooking.addActionListener(e -> editBooking());
        view.manageBookings.addActionListener(e -> manageBookings());
        view.sessionRevenue.addActionListener(e -> showSessionRevenue());
        view.add.addActionListener(e -> saveMovie(null));
        view.edit.addActionListener(e -> { Movie m = selected(); if (m != null) saveMovie(m); });
        view.delete.addActionListener(e -> delete());
        show(data.movies);
        view.setVisible(true);
    }

    private boolean login(boolean adminOnly) {
        LoginDialog dialog = new LoginDialog(view, adminOnly);
        while (true) {
            LoginDialog.Credentials credentials = dialog.prompt();
            if (credentials == null) return false;
            String name = credentials.username.trim();
            String pass = credentials.password;
            if (name.isEmpty() || pass.isEmpty()) { dialog.showError("Enter a username and password."); continue; }
            if (name.contains(",") || pass.contains(",")) { dialog.showError("Commas are not allowed."); continue; }

            if (credentials.createAccount && !adminOnly) {
                if (findUser(name) != null) { dialog.showError("That username is already taken."); continue; }
                String[] created = {name, pass, "customer"};
                data.users.add(created);
                user = created[0];
                isAdmin = false;
                view.setRole(false);
                return true;
            }

            String[] found = findUser(name);
            if (found != null && found[1].equals(pass) && (!adminOnly || found[2].equals("admin"))) {
                user = found[0];
                isAdmin = found[2].equals("admin");
                view.setRole(isAdmin);
                return true;
            }
            dialog.showError(adminOnly
                    ? "Admin credentials required (admin / admin123)."
                    : "Wrong username or password, or create a new account.");
        }
    }

    private void switchToAdmin() {
        if (login(true)) {
            show(data.movies);
            message("Signed in as admin.");
        }
    }

    private void logout() {
        view.setVisible(false);
        user = null;
        isAdmin = false;
        view.setRole(false);
        view.search.setText("");
        view.setSortHint("Use the sort buttons to reorder the list.");
        if (!login(false)) System.exit(0);
        show(data.movies);
        view.setVisible(true);
    }

    private String[] findUser(String name) {
        for (String[] u : data.users) if (u[0].equals(name)) return u;
        return null;
    }

    private void show(List<Movie> list) {
        view.table.setRowCount(0);
        for (Movie m : list)
            view.table.addRow(new Object[]{m.id, m.title, m.description, m.genre, m.date, m.price});
        view.setMovieCount(data.movies.size());
        if (isAdmin) {
            view.summary.setText("welcome, admin");
            view.welcomeDescription.setText("");
            view.setAdminOverview(sessionBookingRows.size(), sessionRevenue(), data.bookings.size(), totalRevenue());
        } else {
            view.summary.setText("Welcome back, " + user + "  -  Here is what is playing at IvoryHall");
            view.welcomeDescription.setText("Pick a showtime below to book seats.");
            view.setMyBookings(myBookingsText());
        }
    }

    private String movieTitle(int id) {
        for (Movie m : data.movies) if (m.id == id) return m.title;
        return "Movie #" + id;
    }

    private String myBookingsText() {
        StringBuilder text = new StringBuilder();
        for (String[] b : data.bookings) {
            if (!b[0].equals(user)) continue;
            text.append(movieTitle(Integer.parseInt(b[1]))).append(" - ").append(b[2]).append(" seat(s), ")
                    .append(b[3]).append(", Rs ").append(b[4]).append('\n');
        }
        return text.length() == 0 ? "No bookings yet." : text.toString().trim();
    }

    private double totalRevenue() {
        double total = 0;
        for (String[] b : data.bookings) total += Double.parseDouble(b[4]);
        return total;
    }

    private double sessionRevenue() {
        double total = 0;
        for (String[] b : sessionBookingRows)
            if (data.bookings.contains(b)) total += Double.parseDouble(b[4]);
        return total;
    }

    /** Partial match on title, description or date. */
    private void linearSearch() {
        String key = view.search.getText().trim().toLowerCase();
        List<Movie> found = new ArrayList<>();
        for (Movie m : data.movies)
            if ((m.title + " " + m.description + " " + m.date).toLowerCase().contains(key)) found.add(m);
        show(found);
        view.setSortHint("Showing " + found.size() + (found.size() == 1 ? " result." : " results."));
        if (found.isEmpty()) message("No movies match.");
    }

    private void binarySearch() {
        List<Movie> list = new ArrayList<>(data.movies);
        insertionSort(list, Comparator.comparing(m -> m.title.toLowerCase()));
        String key = view.search.getText().trim().toLowerCase();
        int low = 0, high = list.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int result = list.get(mid).title.toLowerCase().compareTo(key);
            if (result == 0) {
                show(List.of(list.get(mid)));
                view.setSortHint("Exact title match found.");
                return;
            }
            if (result < 0) low = mid + 1; else high = mid - 1;
        }
        message("No movie has that exact title.");
    }

    private void insertionSort(List<Movie> list, Comparator<Movie> order) {
        for (int i = 1; i < list.size(); i++) {
            Movie current = list.get(i);
            int j = i - 1;
            while (j >= 0 && order.compare(list.get(j), current) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, current);
        }
    }

    /** Each click switches between ascending and descending. */
    private void sort(Comparator<Movie> order, String label) {
        List<Movie> list = new ArrayList<>(data.movies);
        boolean up = ascending;
        insertionSort(list, up ? order : order.reversed());
        ascending = !ascending;
        show(list);
        view.setSortHint("By " + label + ": " + (up ? "low to high" : "high to low") + " â€¢ click again to reverse");
    }

    private Movie selected() {
        int row = view.movieTable.getSelectedRow();
        if (row >= 0)
            for (Movie m : data.movies)
                if (m.id == (int) view.table.getValueAt(row, 0)) return m;
        error("Select a movie from the list first.");
        return null;
    }

    private void book() {
        Movie m = selected();
        if (m == null) return;
        Integer seats = Theme.seats(view, m.title, m.price);
        if (seats == null) return;
        if (seats < 1 || seats > 10) { error("Seats must be from 1 to 10."); return; }
        String[] b = {user, "" + m.id, "" + seats, LocalDate.now().toString(), "" + seats * m.price};
        data.bookings.add(b);
        if (saveBookingChanges()) {
            sessionBookingRows.add(b);
            message("Booked " + seats + " seat(s) for " + m.title + ".");
        }
        show(data.movies);
    }

    private void editBooking() {
        List<String[]> mine = new ArrayList<>();
        for (String[] b : data.bookings) if (b[0].equals(user)) mine.add(b);
        if (mine.isEmpty()) { message("You have no bookings to edit yet."); return; }

        List<String> labels = new ArrayList<>();
        List<Integer> movieIds = new ArrayList<>(), seatCounts = new ArrayList<>();
        for (String[] b : mine) {
            int id = Integer.parseInt(b[1]);
            labels.add(movieTitle(id) + " - " + b[2] + " seat(s), " + b[3] + ", Rs " + b[4]);
            movieIds.add(id);
            seatCounts.add(Integer.parseInt(b[2]));
        }

        BookingDialog.Result choice = new BookingDialog(view, labels, movieIds, seatCounts, data.movies).prompt();
        if (choice == null) return;
        String[] target = mine.get(choice.index);
        if (choice.action == BookingDialog.Action.DELETE) {
            data.bookings.remove(target);
            if (saveBookingChanges()) message("Booking cancelled.");
        } else {
            Movie movie = null;
            for (Movie m : data.movies) if (m.id == choice.movieId) { movie = m; break; }
            if (movie == null) { error("That movie is no longer in the catalogue."); return; }
            target[1] = "" + movie.id;
            target[2] = "" + choice.seats;
            target[4] = "" + (choice.seats * movie.price);
            if (saveBookingChanges())
                message("Booking updated to " + choice.seats + " seat(s) for " + movie.title + ".");
        }
        show(data.movies);
    }

    private void manageBookings() {
        if (data.bookings.isEmpty()) { message("There are no bookings in the current session data."); return; }
        AdminBookingsDialog.Result choice = new AdminBookingsDialog(view, data.bookings, data.movies).prompt();
        if (choice == null) return;
        String[] target = data.bookings.get(choice.index);
        if (choice.action == AdminBookingsDialog.Action.DELETE) {
            data.bookings.remove(target);
            if (saveBookingChanges()) message("Booking removed for " + target[0] + ".");
        } else {
            Movie movie = null;
            for (Movie m : data.movies) if (m.id == choice.movieId) { movie = m; break; }
            if (movie == null) { error("That movie is no longer in the catalogue."); return; }
            target[1] = "" + movie.id;
            target[2] = "" + choice.seats;
            target[4] = "" + (choice.seats * movie.price);
            if (saveBookingChanges()) message("Booking updated for " + target[0] + ".");
        }
        show(data.movies);
    }

    private void showSessionRevenue() {
        int count = 0;
        for (String[] b : sessionBookingRows) if (data.bookings.contains(b)) count++;
        message("Total revenue from ticket sales in the current session: Rs "
                + String.format("%.2f", totalRevenue())
                + "\nBookings recorded: " + data.bookings.size()
                + "\n\nRevenue from bookings made since launch: Rs "
                + String.format("%.2f", sessionRevenue())
                + "\nBookings made since launch: " + count);
    }

    private boolean saveBookingChanges() {
        try { data.saveBookings(); return true; }
        catch (IOException e) { error("Could not save bookings: " + e.getMessage()); return false; }
    }

    private void saveMovie(Movie old) {
        String[] labels = {"Title", "Description", "Genre", "Date (YYYY-MM-DD)", "Price"};
        String[] values = old == null ? new String[]{"", "", "", "", ""}
                : new String[]{old.title, old.description, old.genre, "" + old.date, "" + old.price};
        values = Theme.movieForm(view, values);
        if (values == null) return;
        for (int i = 0; i < 5; i++) {
            if (values[i].isEmpty() || values[i].contains(",")) {
                error(labels[i] + " is required, without commas.");
                return;
            }
        }
        try {
            LocalDate date = LocalDate.parse(values[3]);
            double price = Double.parseDouble(values[4]);
            if (date.isBefore(LocalDate.now()) || date.isAfter(LocalDate.now().plusYears(1))) { error("Date must be within the next year."); return; }
            if (!(price >= 0)) { error("Price cannot be negative."); return; }
            int id = 1;
            for (Movie m : data.movies) id = Math.max(id, m.id + 1);
            Movie movie = new Movie(old == null ? id : old.id, values[0], values[1], values[2], date, price);
            if (old == null) data.movies.add(movie);
            else data.movies.set(data.movies.indexOf(old), movie);
            save();
        } catch (DateTimeParseException e) {
            error("Write the date as YYYY-MM-DD, such as 2027-01-20.");
        } catch (NumberFormatException e) {
            error("Price must be a number, such as 350.");
        }
    }

    private void delete() {
        Movie m = selected();
        if (m != null && Theme.confirm(view, "Delete movie", "Delete \"" + m.title + "\" from the catalogue?")) {
            data.movies.remove(m);
            save();
        }
    }

    private void save() {
        try { data.save(); message("Saved."); }
        catch (IOException e) { error("Could not save: " + e.getMessage()); }
        show(data.movies);
    }

    private void message(String text) { Theme.message(view, "IvoryHall", text); }

    private void error(String text) { Theme.error(view, "IvoryHall", text); }
}
