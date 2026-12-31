package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class CinemaView extends JFrame {
    public final JLabel summary = new JLabel();
    public final DefaultTableModel table = new DefaultTableModel(
            new String[]{"ID", "Title", "Description", "Genre", "Date", "Price"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    public final JTable movieTable = new JTable(table);
    public final JTextField search = new Theme.RoundField("Search by title, description or date...", 24);
    public final JButton find = new Theme.RoundButton("Search", Theme.ButtonStyle.PRIMARY),
            exact = new Theme.RoundButton("Exact title", Theme.ButtonStyle.SECONDARY),
            byPrice = new Theme.RoundButton("Price", Theme.ButtonStyle.GHOST),
            byDate = new Theme.RoundButton("Date", Theme.ButtonStyle.GHOST),
            book = new Theme.RoundButton("Book tickets", Theme.ButtonStyle.PRIMARY),
            editBooking = new Theme.RoundButton("Edit booking", Theme.ButtonStyle.SECONDARY),
            add = new Theme.RoundButton("Add movie", Theme.ButtonStyle.SECONDARY),
            edit = new Theme.RoundButton("Update movie", Theme.ButtonStyle.SECONDARY),
            delete = new Theme.RoundButton("Delete movie", Theme.ButtonStyle.DANGER),
            manageBookings = new Theme.RoundButton("Session bookings", Theme.ButtonStyle.SECONDARY),
            sessionRevenue = new Theme.RoundButton("Session revenue", Theme.ButtonStyle.PRIMARY);

    public final Theme.ActionBadge roleBadge = new Theme.ActionBadge(
            "CUSTOMER  \u25be", Theme.IVORY_DEEP, Theme.INK, Theme.LINE_STRONG);
    public final JPopupMenu roleMenu = new JPopupMenu();
    public final JMenuItem switchToAdminItem = new JMenuItem("Switch to admin...");
    public final JMenuItem logoutItem = new JMenuItem("Log out");
    public final JLabel sortHint = Theme.subtitle("Use the sort buttons to reorder the list.");
    public final JLabel welcomeDescription = Theme.subtitle("Pick a showtime below to book seats.");
    private final JLabel status = Theme.subtitle("");
    private final Theme.Badge movieCount = new Theme.Badge("0 movies", Theme.RED_SOFT, Theme.RED);
    private final JSeparator adminDivider = new JSeparator(JSeparator.VERTICAL);
    private final Theme.Card myBookings = new Theme.Card(Theme.RED, true);
    private final JTextArea myBookingsList = new JTextArea();
    private final Theme.Card adminOverview = new Theme.Card(Theme.RED, true);
    private final JLabel sessionBookingsLabel = Theme.subtitle("Bookings this session: 0");
    private final JLabel sessionRevenueLabel = Theme.subtitle("Revenue this session: Rs 0.00");
    private final JLabel savedBookingsLabel = Theme.subtitle("Saved bookings: 0");
    private final JLabel savedRevenueLabel = Theme.subtitle("Saved revenue: Rs 0.00");

    public CinemaView() {
        super("IvoryHall");
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        Theme.install();
        getRootPane().setBorder(BorderFactory.createLineBorder(Theme.LINE_STRONG));
        setBackground(Theme.IVORY);

        add(buildBanner(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        buildRoleMenu();

        setSize(1180, 920);
        setMinimumSize(new Dimension(980, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JPanel buildBanner() {
        Theme.Banner banner = new Theme.Banner();
        banner.setLayout(new BorderLayout());

        JPanel identity = new JPanel(new GridBagLayout());
        identity.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;
        JLabel brand = new JLabel("IVORYHALL");
        brand.setFont(Theme.BRAND);
        brand.setForeground(Theme.PAPER);
        identity.add(brand, c);
        c.gridy = 1;
        c.insets = new Insets(2, 2, 0, 0);
        JLabel tagline = new JLabel("MOVIE TICKETS  â€¢  SHOWTIMES  â€¢  BOOKINGS");
        tagline.setFont(Theme.SMALL);
        tagline.setForeground(new Color(255, 253, 249, 215));
        identity.add(tagline, c);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(roleBadge);

        banner.add(identity, BorderLayout.WEST);
        banner.add(right, BorderLayout.EAST);
        return banner;
    }

    private void buildRoleMenu() {
        switchToAdminItem.setFont(Theme.BODY_BOLD);
        logoutItem.setFont(Theme.BODY_BOLD);
        roleMenu.add(switchToAdminItem);
        roleMenu.add(logoutItem);
        roleBadge.setToolTipText("Switch role or log out");
        roleBadge.setAction(() -> roleMenu.show(roleBadge,
                roleBadge.getWidth() - roleMenu.getPreferredSize().width,
                roleBadge.getHeight() + 4));
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.IVORY);
        content.setBorder(new EmptyBorder(18, 22, 14, 22));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        top.add(buildWelcome());
        top.add(Box.createVerticalStrut(12));

        JPanel findRow = new JPanel(new BorderLayout(14, 0));
        findRow.setOpaque(false);
        findRow.add(buildSearch(), BorderLayout.CENTER);
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.add(buildMyBookings());
        side.add(Box.createVerticalStrut(10));
        side.add(buildAdminOverview());
        findRow.add(side, BorderLayout.EAST);
        top.add(findRow);
        top.add(Box.createVerticalStrut(12));

        content.add(top, BorderLayout.NORTH);
        content.add(buildMovies(), BorderLayout.CENTER);
        content.add(buildActions(), BorderLayout.SOUTH);
        return content;
    }

    private JPanel buildWelcome() {
        Theme.Card card = new Theme.Card(Theme.RED, false);
        card.setBorder(new EmptyBorder(12, 20, 12, 20));
        card.setLayout(new BorderLayout());
        summary.setFont(Theme.HEADING);
        summary.setForeground(Theme.INK);
        card.add(summary, BorderLayout.NORTH);
        card.add(welcomeDescription, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildMyBookings() {
        myBookings.setBorder(new EmptyBorder(14, 18, 14, 18));
        myBookings.setPreferredSize(new Dimension(320, 146));
        myBookings.setMaximumSize(new Dimension(320, 146));
        myBookings.setLayout(new BorderLayout(0, 10));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Theme.heading("My bookings"), BorderLayout.WEST);
        titleRow.add(Theme.subtitle("Your bookings"), BorderLayout.EAST);
        myBookings.add(titleRow, BorderLayout.NORTH);

        myBookingsList.setEditable(false);
        myBookingsList.setLineWrap(true);
        myBookingsList.setWrapStyleWord(true);
        myBookingsList.setFont(Theme.BODY);
        myBookingsList.setBackground(Theme.PAPER);
        myBookingsList.setForeground(Theme.INK);
        myBookingsList.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane scroll = new JScrollPane(myBookingsList);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.PAPER);
        myBookings.add(scroll, BorderLayout.CENTER);
        return myBookings;
    }

    private JPanel buildAdminOverview() {
        adminOverview.setBorder(new EmptyBorder(14, 18, 14, 18));
        adminOverview.setPreferredSize(new Dimension(320, 146));
        adminOverview.setMaximumSize(new Dimension(320, 146));
        adminOverview.setLayout(new BoxLayout(adminOverview, BoxLayout.Y_AXIS));
        adminOverview.add(Theme.heading("Session overview"));
        adminOverview.add(Box.createVerticalStrut(10));
        for (JLabel label : new JLabel[]{sessionBookingsLabel, sessionRevenueLabel, savedBookingsLabel, savedRevenueLabel}) {
            label.setAlignmentX(LEFT_ALIGNMENT);
            adminOverview.add(label);
            adminOverview.add(Box.createVerticalStrut(4));
        }
        adminOverview.setVisible(false);
        return adminOverview;
    }

    private JPanel buildSearch() {
        Theme.Card card = new Theme.Card(Theme.RED, true);
        card.setBorder(new EmptyBorder(14, 20, 14, 20));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Theme.heading("Find a movie"), BorderLayout.WEST);
        titleRow.add(Theme.subtitle("Partial match on title, description or date"), BorderLayout.EAST);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        card.add(titleRow);
        card.add(Box.createVerticalStrut(12));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(LEFT_ALIGNMENT);
        search.setPreferredSize(new Dimension(330, 40));
        searchRow.add(search);
        searchRow.add(find);
        searchRow.add(exact);
        card.add(searchRow);
        card.add(Box.createVerticalStrut(10));

        JPanel sortRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sortRow.setOpaque(false);
        sortRow.setAlignmentX(LEFT_ALIGNMENT);
        sortRow.add(Theme.caption("SORT BY"));
        sortRow.add(byPrice);
        sortRow.add(byDate);
        sortRow.add(sortHint);
        card.add(sortRow);
        return card;
    }

    private JPanel buildMovies() {
        Theme.Card card = new Theme.Card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(Theme.heading("Now Showing"), BorderLayout.WEST);
        headerRow.add(movieCount, BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);

        configureTable();
        JScrollPane scroll = new JScrollPane(movieTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.PAPER);
        card.add(scroll, BorderLayout.CENTER);

        card.add(Theme.subtitle("Click a row to select a movie before booking, updating or deleting."), BorderLayout.SOUTH);
        return card;
    }

    private void configureTable() {
        movieTable.setRowHeight(42);
        movieTable.setPreferredScrollableViewportSize(new Dimension(900, 240));
        movieTable.setShowGrid(false);
        movieTable.setIntercellSpacing(new Dimension(0, 0));
        movieTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        movieTable.setFillsViewportHeight(true);
        movieTable.setBackground(Theme.PAPER);
        movieTable.setFont(Theme.BODY);
        movieTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        movieTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        movieTable.getColumnModel().getColumn(0).setMaxWidth(80);
        movieTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        movieTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        movieTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        movieTable.getColumnModel().getColumn(4).setPreferredWidth(125);
        movieTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        movieTable.getColumnModel().getColumn(5).setMaxWidth(120);

        movieTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setOpaque(true);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setFont(col == 1 || col == 5 ? Theme.BODY_BOLD : Theme.BODY);
                setForeground(selected ? Theme.RED_DARK : Theme.INK);
                setBackground(selected ? Theme.RED_SOFT
                        : (row % 2 == 0 ? Theme.PAPER : Theme.IVORY));
                setHorizontalAlignment(col == 0 || col == 5 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setText(col == 5 && value != null ? "Rs " + value : (value == null ? "" : value.toString()));
                setToolTipText(col == 2 ? getText() : null);
                return this;
            }
        });

        movieTable.getColumnModel().getColumn(3).setCellRenderer((t, value, selected, focus, row, col) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            cell.setOpaque(true);
            cell.setBackground(selected ? Theme.RED_SOFT : (row % 2 == 0 ? Theme.PAPER : Theme.IVORY));
            cell.add(new Theme.Badge(String.valueOf(value),
                    selected ? Theme.RED : Theme.RED_SOFT,
                    selected ? Theme.PAPER : Theme.RED));
            return cell;
        });

        JTableHeader header = movieTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setOpaque(true);
                setBackground(Theme.RED);
                setForeground(Theme.PAPER);
                setFont(Theme.BODY_BOLD);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(col == 0 || col == 5 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        });
    }

    private JPanel buildActions() {
        Theme.Card card = new Theme.Card(Theme.RED, false);
        card.setBorder(new EmptyBorder(12, 20, 12, 20));
        card.setLayout(new BorderLayout());

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Theme.heading("Actions"), BorderLayout.WEST);
        titleRow.add(Theme.subtitle("Admin tools appear when signed in as admin"), BorderLayout.EAST);
        card.add(titleRow, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        buttons.setOpaque(false);
        buttons.add(book);
        buttons.add(editBooking);
        adminDivider.setPreferredSize(new Dimension(1, 28));
        buttons.add(adminDivider);
        buttons.add(manageBookings);
        buttons.add(sessionRevenue);
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.IVORY_DEEP);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
                new EmptyBorder(8, 24, 8, 24)));
        footer.add(status, BorderLayout.WEST);
        JLabel credit = Theme.subtitle("CineBook  â€¢  Ivory & Crimson Edition");
        footer.add(credit, BorderLayout.EAST);
        return footer;
    }

    public void setMovieCount(int movies) {
        movieCount.setText(movies + (movies == 1 ? " movie" : " movies"));
    }

    public void setMyBookings(String text) { myBookingsList.setText(text); }

    public void setSortHint(String text) { sortHint.setText(text); }

    public void setStatus(String text) { status.setText(text); }

    public void setAdminOverview(int sessionBookings, double sessionRevenue, int savedBookings, double savedRevenue) {
        sessionBookingsLabel.setText("Bookings this session: " + sessionBookings);
        sessionRevenueLabel.setText("Revenue this session: Rs " + String.format("%.2f", sessionRevenue));
        savedBookingsLabel.setText("Saved bookings: " + savedBookings);
        savedRevenueLabel.setText("Saved revenue: Rs " + String.format("%.2f", savedRevenue));
    }

    public void setRole(boolean admin) {
        book.setVisible(!admin);
        editBooking.setVisible(!admin);
        myBookings.setVisible(!admin);
        adminOverview.setVisible(admin);
        add.setVisible(admin);
        edit.setVisible(admin);
        delete.setVisible(admin);
        manageBookings.setVisible(admin);
        sessionRevenue.setVisible(admin);
        adminDivider.setVisible(admin);
        roleBadge.setColors(admin ? Theme.RED : Theme.IVORY_DEEP,
                admin ? Theme.PAPER : Theme.INK,
                admin ? Theme.RED_DARK : Theme.LINE_STRONG);
        roleBadge.setText(admin ? "ADMIN  \u25be" : "CUSTOMER  \u25be");
        switchToAdminItem.setEnabled(!admin);
        setStatus(admin
                ? "Admin mode: manage movies, review session bookings, and check ticket revenue."
                : "Select a movie to book tickets, or use Edit booking to update or cancel a booking.");
    }

}
