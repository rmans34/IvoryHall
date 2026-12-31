package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Movie;

public class AdminBookingsDialog extends JDialog {
    public enum Action { UPDATE, DELETE }

    public static class Result {
        public final Action action;
        public final int index;
        public final int movieId;
        public final int seats;

        Result(Action action, int index, int movieId, int seats) {
            this.action = action;
            this.index = index;
            this.movieId = movieId;
            this.seats = seats;
        }
    }

    private final DefaultTableModel table = new DefaultTableModel(
            new String[]{"Account", "Movie", "Seats", "Date", "Total (Rs)"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable bookingTable = new JTable(table);
    private final List<String[]> bookings;
    private final List<Movie> movies;
    private final Theme.RoundButton update = new Theme.RoundButton("Edit selected", Theme.ButtonStyle.SECONDARY),
            delete = new Theme.RoundButton("Delete selected", Theme.ButtonStyle.DANGER),
            close = new Theme.RoundButton("Close", Theme.ButtonStyle.GHOST);
    private boolean approved;
    private Result result;
    private int dragX, dragY;

    public AdminBookingsDialog(Frame parent, List<String[]> bookings, List<Movie> movies) {
        super(parent, "IvoryHall - Session bookings", true);
        this.bookings = bookings;
        this.movies = movies;
        setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Theme.paintRounded(g, 0, 0, getWidth(), getHeight(), 18, Theme.IVORY, Theme.LINE_STRONG);
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));

        Theme.Banner banner = new Theme.Banner();
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("IVORYHALL");
        brand.setFont(Theme.BRAND);
        brand.setForeground(Theme.PAPER);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        JLabel tag = new JLabel("Current session bookings by account");
        tag.setFont(Theme.SMALL);
        tag.setForeground(new Color(255, 253, 249, 210));
        tag.setAlignmentX(LEFT_ALIGNMENT);
        banner.add(brand);
        banner.add(Box.createVerticalStrut(6));
        banner.add(tag);
        root.add(banner, BorderLayout.NORTH);

        bookingTable.setRowHeight(34);
        bookingTable.setFont(Theme.BODY);
        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingTable.setFillsViewportHeight(true);
        bookingTable.setBackground(Theme.PAPER);
        bookingTable.setShowGrid(false);
        bookingTable.setIntercellSpacing(new Dimension(0, 0));
        bookingTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setOpaque(true);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setFont(col == 4 ? Theme.BODY_BOLD : Theme.BODY);
                setForeground(selected ? Theme.RED_DARK : Theme.INK);
                setBackground(selected ? Theme.RED_SOFT : (row % 2 == 0 ? Theme.PAPER : Theme.IVORY));
                setHorizontalAlignment(col >= 2 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        });

        JTableHeader header = bookingTable.getTableHeader();
        header.setFont(Theme.BODY_BOLD);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setOpaque(true);
                setBackground(Theme.RED);
                setForeground(Theme.PAPER);
                setFont(Theme.BODY_BOLD);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(col >= 2 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(bookingTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.PAPER);
        scroll.setPreferredSize(new Dimension(700, 280));

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.gridx = 0; c.gridy = 0;
        c.insets = new Insets(0, 0, 10, 0);
        body.add(Theme.caption("SESSION BOOKINGS"), c);
        c.gridy = 1;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 14, 0);
        body.add(scroll, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(close);
        actions.add(delete);
        actions.add(update);
        c.gridy = 2;
        c.weighty = 0;
        c.insets = new Insets(0, 0, 0, 0);
        body.add(actions, c);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        setSize(780, 500);
        setLocationRelativeTo(parent);

        banner.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) { dragX = e.getX(); dragY = e.getY(); }
        });
        banner.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override public void mouseDragged(java.awt.event.MouseEvent e) {
                setLocation(getX() + e.getX() - dragX, getY() + e.getY() - dragY);
            }
        });

        bookingTable.getSelectionModel().addListSelectionListener(e -> {
            boolean enabled = bookingTable.getSelectedRow() >= 0;
            update.setEnabled(enabled);
            delete.setEnabled(enabled);
        });
        update.addActionListener(e -> updateSelected());
        delete.addActionListener(e -> deleteSelected());
        close.addActionListener(e -> dispose());
    }

    public Result prompt() {
        refresh();
        approved = false;
        result = null;
        if (table.getRowCount() > 0) bookingTable.getSelectionModel().setSelectionInterval(0, 0);
        update.setEnabled(table.getRowCount() > 0);
        delete.setEnabled(table.getRowCount() > 0);
        setVisible(true);
        return approved ? result : null;
    }

    private void refresh() {
        table.setRowCount(0);
        for (String[] b : bookings) {
            table.addRow(new Object[]{b[0], movieTitle(Integer.parseInt(b[1])), b[2], b[3], b[4]});
        }
    }

    private String movieTitle(int id) {
        for (Movie m : movies) if (m.id == id) return m.title;
        return "Movie #" + id;
    }

    private void updateSelected() {
        int index = bookingTable.getSelectedRow();
        if (index < 0) { Theme.error(this, "IvoryHall", "Select a booking first."); return; }
        String[] booking = bookings.get(index);
        Object[] choice = editChoice(booking);
        if (choice == null) return;
        approved = true;
        result = new Result(Action.UPDATE, index, (Integer) choice[0], (Integer) choice[1]);
        dispose();
    }

    private Object[] editChoice(String[] booking) {
        if (movies.isEmpty()) { Theme.error(this, "IvoryHall", "There are no movies in the catalogue."); return null; }
        String[] names = new String[movies.size()];
        int selected = 0;
        int currentMovieId = Integer.parseInt(booking[1]);
        int currentSeats = Integer.parseInt(booking[2]);
        for (int i = 0; i < movies.size(); i++) {
            names[i] = movies.get(i).title;
            if (movies.get(i).id == currentMovieId) selected = i;
        }
        JComboBox<String> movieBox = new JComboBox<>(names);
        movieBox.setSelectedIndex(selected);
        movieBox.setFont(Theme.BODY_BOLD);

        SpinnerNumberModel model = new SpinnerNumberModel(currentSeats, 1, 10, 1);
        JSpinner seatSpinner = new JSpinner(model);
        seatSpinner.setFont(Theme.BODY_BOLD);
        JLabel total = new JLabel();
        total.setFont(Theme.BODY_BOLD);
        total.setForeground(Theme.RED);
        Runnable refreshTotal = () -> total.setText("Total: Rs "
                + (model.getNumber().intValue() * movies.get(movieBox.getSelectedIndex()).price));
        refreshTotal.run();
        movieBox.addActionListener(e -> refreshTotal.run());
        seatSpinner.addChangeListener(e -> refreshTotal.run());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Account:"), c);
        c.gridx = 1;
        form.add(new JLabel(booking[0]), c);
        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Movie:"), c);
        c.gridx = 1;
        form.add(movieBox, c);
        c.gridx = 0; c.gridy = 2;
        form.add(new JLabel("Seats (1 to 10):"), c);
        c.gridx = 1;
        form.add(seatSpinner, c);
        c.gridx = 1; c.gridy = 3;
        form.add(total, c);

        if (JOptionPane.showConfirmDialog(this, form, "Edit booking",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.OK_OPTION) return null;
        return new Object[]{movies.get(movieBox.getSelectedIndex()).id, model.getNumber().intValue()};
    }

    private void deleteSelected() {
        int index = bookingTable.getSelectedRow();
        if (index < 0) { Theme.error(this, "IvoryHall", "Select a booking first."); return; }
        String[] b = bookings.get(index);
        if (!Theme.confirm(this, "Delete booking",
                "Cancel this booking?\n" + b[0] + " - " + movieTitle(Integer.parseInt(b[1])) + " - " + b[2] + " seat(s)")) return;
        approved = true;
        result = new Result(Action.DELETE, index, Integer.parseInt(b[1]), Integer.parseInt(b[2]));
        dispose();
    }
}
