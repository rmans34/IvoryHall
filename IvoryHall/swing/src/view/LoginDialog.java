package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginDialog extends JDialog {
    public static class Credentials {
        public final String username, password;
        public final boolean createAccount;
        Credentials(String username, String password, boolean createAccount) {
            this.username = username;
            this.password = password;
            this.createAccount = createAccount;
        }
    }

    private final Theme.RoundField username = new Theme.RoundField("Choose a username", 18);
    private final Theme.RoundPasswordField password = new Theme.RoundPasswordField();
    private final JLabel error = new JLabel(" ");
    private final JButton signIn = new Theme.RoundButton("Sign in", Theme.ButtonStyle.PRIMARY);
    private final JButton create = new Theme.RoundButton("Create account", Theme.ButtonStyle.SECONDARY);
    private boolean approved;
    private boolean createAccount;
    private int dragX, dragY;

    public LoginDialog(Frame parent) { this(parent, false); }

    public LoginDialog(Frame parent, boolean adminOnly) {
        super(parent, adminOnly ? "IvoryHall - Admin sign in" : "IvoryHall - Sign in", true);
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
        JLabel tag = new JLabel(adminOnly
                ? "Sign in with admin credentials to manage the catalogue"
                : "Your seat awaits - sign in or create a session account");
        tag.setFont(Theme.SMALL);
        tag.setForeground(new Color(255, 253, 249, 210));
        tag.setAlignmentX(LEFT_ALIGNMENT);
        banner.add(brand);
        banner.add(Box.createVerticalStrut(6));
        banner.add(tag);
        root.add(banner, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(26, 32, 24, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 7, 0);

        c.gridx = 0; c.gridy = 0;
        body.add(Theme.caption("USERNAME"), c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 16, 0);
        body.add(username, c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 7, 0);
        body.add(Theme.caption("PASSWORD"), c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 12, 0);
        body.add(password, c);

        c.gridy = 4;
        c.insets = new Insets(0, 0, 12, 0);
        error.setFont(Theme.SMALL);
        error.setForeground(Theme.RED);
        error.setPreferredSize(new Dimension(320, 18));
        body.add(error, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton cancel = new Theme.RoundButton("Cancel", Theme.ButtonStyle.GHOST);
        actions.add(cancel);
        if (!adminOnly) actions.add(create);
        actions.add(signIn);
        c.gridy = 5;
        c.insets = new Insets(2, 0, 0, 0);
        body.add(actions, c);

        c.gridy = 6;
        c.insets = new Insets(18, 0, 0, 0);
        JLabel hint = new JLabel(adminOnly
                ? "Admin: admin / admin123."
                : "Admin: admin / admin123. New accounts last for this session only.");
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.MUTED);
        body.add(hint, c);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        setSize(440, 430);
        setLocationRelativeTo(parent);

        banner.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) { dragX = e.getX(); dragY = e.getY(); }
        });
        banner.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override public void mouseDragged(java.awt.event.MouseEvent e) {
                setLocation(getX() + e.getX() - dragX, getY() + e.getY() - dragY);
            }
        });

        signIn.addActionListener(e -> submit(false));
        create.addActionListener(e -> submit(true));
        username.addActionListener(e -> password.requestFocusInWindow());
        password.addActionListener(e -> submit(false));
        cancel.addActionListener(e -> dispose());
    }

    private void submit(boolean create) {
        approved = true;
        createAccount = create;
        dispose();
    }

    public Credentials prompt() {
        username.setText("");
        password.setText("");
        error.setText(" ");
        approved = false;
        createAccount = false;
        setVisible(true);
        return approved ? new Credentials(username.getText().trim(), new String(password.getPassword()), createAccount) : null;
    }

    public void showError(String text) {
        error.setText(text);
        revalidate();
        repaint();
        password.setText("");
        password.requestFocusInWindow();
    }
}
