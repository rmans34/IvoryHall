package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Movie;

public class BookingDialog extends JDialog {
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

    private final DefaultListModel<String> items = new DefaultListModel<>();
    private final JList<String> bookingList = new JList<>(items);
    private final List<Integer> movieIds, seats;
    private final List<Movie> movies;
    private final Theme.RoundButton update = new Theme.RoundButton("Update booking", Theme.ButtonStyle.PRIMARY),
            delete = new Theme.RoundButton("Delete booking", Theme.ButtonStyle.DANGER),
            close = new Theme.RoundButton("Close", Theme.ButtonStyle.GHOST);
    private boolean approved;
    private Result result;
    private int dragX, dragY;

    public BookingDialog(Frame parent, List<String> labels, List<Integer> movieIds,
                         List<Integer> seats, List<Movie> movies) {
        super(parent, "IvoryHall - My bookings", true);
        this.movieIds = movieIds;
        this.seats = seats;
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
        JLabel tag = new JLabel("Your bookings - update a reservation or cancel it");
        tag.setFont(Theme.SMALL);
        tag.setForeground(new Color(255, 253, 249, 210));
        tag.setAlignmentX(LEFT_ALIGNMENT);
        banner.add(brand);
        banner.add(Box.createVerticalStrut(6));
        banner.add(tag);
        root.add(banner, BorderLayout.NORTH);

        for (String label : labels) items.addElement(label);
        bookingList.setFont(Theme.BODY);
        bookingList.setBackground(Theme.PAPER);
        bookingList.setForeground(Theme.INK);
        bookingList.setSelectionBackground(Theme.RED_SOFT);
        bookingList.setSelectionForeground(Theme.RED_DARK);
        bookingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingList.setFixedCellHeight(34);
        bookingList.setBorder(new EmptyBorder(6, 8, 6, 8));

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 28, 20, 28));
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        c.gridx = 0; c.gridy = 0;
        body.add(Theme.caption("SELECT A BOOKING"), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 16, 0);
        JScrollPane scroll = new JScrollPane(bookingList);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.PAPER);
        scroll.setPreferredSize(new Dimension(440, Math.min(240, 40 + labels.size() * 34)));
        body.add(scroll, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(close);
        actions.add(delete);
        actions.add(update);
        c.gridy = 2;
        c.insets = new Insets(0, 0, 12, 0);
        body.add(actions, c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        body.add(Theme.subtitle("Update changes the movie and seat count; Delete cancels the booking."), c);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        setSize(520, 420);
        setLocationRelativeTo(parent);

        banner.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) { dragX = e.getX(); dragY = e.getY(); }
        });
        banner.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override public void mouseDragged(java.awt.event.MouseEvent e) {
                setLocation(getX() + e.getX() - dragX, getY() + e.getY() - dragY);
            }
        });

        bookingList.addListSelectionListener(e -> {
            boolean enabled = bookingList.getSelectedIndex() >= 0;
            update.setEnabled(enabled);
            delete.setEnabled(enabled);
        });
        update.addActionListener(e -> updateSelected());
        delete.addActionListener(e -> deleteSelected());
        close.addActionListener(e -> dispose());
    }

    public Result prompt() {
        if (items.isEmpty()) return null;
        bookingList.setSelectedIndex(0);
        approved = false;
        result = null;
        setVisible(true);
        return approved ? result : null;
    }

    private void updateSelected() {
        int index = bookingList.getSelectedIndex();
        if (index < 0) { Theme.error(this, "IvoryHall", "Select a booking first."); return; }
        Object[] choice = editChoice(index);
        if (choice == null) return;
        approved = true;
        result = new Result(Action.UPDATE, index, (Integer) choice[0], (Integer) choice[1]);
        dispose();
    }

    private Object[] editChoice(int index) {
        if (movies.isEmpty()) { Theme.error(this, "IvoryHall", "There are no movies in the catalogue."); return null; }
        String[] names = new String[movies.size()];
        int selected = 0;
        for (int i = 0; i < movies.size(); i++) {
            names[i] = movies.get(i).title;
            if (movies.get(i).id == movieIds.get(index)) selected = i;
        }
        JComboBox<String> movieBox = new JComboBox<>(names);
        movieBox.setSelectedIndex(selected);
        movieBox.setFont(Theme.BODY_BOLD);

        SpinnerNumberModel model = new SpinnerNumberModel(seats.get(index).intValue(), 1, 10, 1);
        JSpinner seatSpinner = new JSpinner(model);
        seatSpinner.setFont(Theme.BODY_BOLD);
        JLabel total = new JLabel();
        total.setFont(Theme.BODY_BOLD);
        total.setForeground(Theme.RED);
        Runnable refresh = () -> total.setText("Total: Rs "
                + (model.getNumber().intValue() * movies.get(movieBox.getSelectedIndex()).price));
        refresh.run();
        movieBox.addActionListener(e -> refresh.run());
        seatSpinner.addChangeListener(e -> refresh.run());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Movie:"), c);
        c.gridx = 1;
        form.add(movieBox, c);
        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Seats (1 to 10):"), c);
        c.gridx = 1;
        form.add(seatSpinner, c);
        c.gridx = 1; c.gridy = 2;
        form.add(total, c);

        if (JOptionPane.showConfirmDialog(this, form, "Update booking",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.OK_OPTION) return null;
        return new Object[]{movies.get(movieBox.getSelectedIndex()).id, model.getNumber().intValue()};
    }

    private void deleteSelected() {
        int index = bookingList.getSelectedIndex();
        if (index < 0) { Theme.error(this, "IvoryHall", "Select a booking first."); return; }
        if (!Theme.confirm(this, "Delete booking",
                "Cancel this booking?\n" + items.getElementAt(index))) return;
        approved = true;
        result = new Result(Action.DELETE, index, movieIds.get(index), seats.get(index));
        dispose();
    }
}
