package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

public final class Theme {
    public static final Color IVORY = new Color(250, 247, 240);
    public static final Color IVORY_DEEP = new Color(242, 236, 225);
    public static final Color PAPER = new Color(255, 253, 249);
    public static final Color RED = new Color(178, 34, 52);
    public static final Color RED_DARK = new Color(140, 26, 40);
    public static final Color RED_LIGHT = new Color(212, 70, 85);
    public static final Color RED_SOFT = new Color(252, 233, 236);
    public static final Color INK = new Color(44, 36, 35);
    public static final Color MUTED = new Color(122, 110, 105);
    public static final Color LINE = new Color(231, 222, 209);
    public static final Color LINE_STRONG = new Color(212, 200, 184);

    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font HEADING = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font BRAND = new Font("Georgia", Font.BOLD, 30);

    public enum ButtonStyle { PRIMARY, SECONDARY, DANGER, GHOST }

    private Theme() {}

    public static void install() {
        UIManager.put("Panel.background", IVORY);
        UIManager.put("OptionPane.background", IVORY);
        UIManager.put("OptionPane.messageForeground", INK);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BODY_BOLD);
        UIManager.put("Label.foreground", INK);
        UIManager.put("Label.font", BODY);
        UIManager.put("Button.background", PAPER);
        UIManager.put("Button.foreground", INK);
        UIManager.put("Button.font", BODY_BOLD);
        UIManager.put("TextField.background", PAPER);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.background", PAPER);
        UIManager.put("PasswordField.foreground", INK);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("TextArea.background", PAPER);
        UIManager.put("TextArea.foreground", INK);
        UIManager.put("TextArea.font", BODY);
        UIManager.put("ScrollPane.background", IVORY);
        UIManager.put("Viewport.background", PAPER);
        UIManager.put("Table.background", PAPER);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.font", BODY);
        UIManager.put("Table.selectionBackground", RED_SOFT);
        UIManager.put("Table.selectionForeground", RED_DARK);
        UIManager.put("TableHeader.background", RED);
        UIManager.put("TableHeader.foreground", PAPER);
        UIManager.put("TableHeader.font", BODY_BOLD);
        UIManager.put("ToolTip.background", INK);
        UIManager.put("ToolTip.foreground", PAPER);
        UIManager.put("Separator.foreground", LINE);
    }

    public static void paintRounded(Graphics g, int x, int y, int w, int h, int r, Color fill, Color stroke) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int radius = Math.min(r, Math.min(w, h) / 2);
        if (fill != null) {
            g2.setColor(fill);
            g2.fillRoundRect(x, y, w, h, radius, radius);
        }
        if (stroke != null) {
            g2.setColor(stroke);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
        }
        g2.dispose();
    }

    public static void paintField(Graphics g, JTextComponent field) {
        boolean focused = field.hasFocus();
        paintRounded(g, 0, 0, field.getWidth(), field.getHeight(), 10,
                PAPER, focused ? RED_LIGHT : LINE_STRONG);
        if (focused) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), 35));
            g2.fillRoundRect(1, 1, field.getWidth() - 2, field.getHeight() - 2, 10, 10);
            g2.dispose();
        }
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(HEADING);
        l.setForeground(INK);
        return l;
    }

    public static JLabel subtitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL);
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel caption(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL);
        l.setForeground(MUTED);
        return l;
    }

    public static class Banner extends JPanel {
        public Banner() {
            setOpaque(false);
            setBorder(new EmptyBorder(22, 30, 22, 30));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, RED, getWidth(), getHeight(), RED_DARK));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(255, 253, 249, 16));
            g2.fillOval(getWidth() - 150, -70, 220, 220);
            g2.fillOval(getWidth() - 70, 40, 130, 130);
            g2.setColor(new Color(255, 253, 249, 55));
            g2.fillRect(0, getHeight() - 3, getWidth(), 3);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class Card extends JPanel {
        private final Color accent;
        private final boolean topAccent;

        public Card() { this(null, false); }

        public Card(Color accent, boolean topAccent) {
            this.accent = accent;
            this.topAccent = topAccent;
            setOpaque(false);
            setBorder(new EmptyBorder(18, 22, 18, 22));
        }

        @Override protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight(), pad = 4;
            if (w <= pad * 2 || h <= pad * 2) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(44, 36, 35, 14));
            g2.fillRoundRect(pad, pad + 3, w - pad * 2, h - pad * 2, 18, 18);
            paintRounded(g2, pad, pad, w - pad * 2, h - pad * 2 - 3, 18, PAPER, LINE);
            if (accent != null) {
                if (topAccent) g2.fillRoundRect(pad + 18, pad, 64, 4, 3, 3);
                else g2.fillRoundRect(pad, pad + 14, 4, h - pad * 2 - 32, 3, 3);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundButton extends JButton {
        private final Color fill, hover, text, stroke;
        private boolean over;

        public RoundButton(String label, ButtonStyle style) {
            super(label);
            switch (style) {
                case PRIMARY:
                    fill = RED; hover = RED_DARK; text = PAPER; stroke = RED; break;
                case DANGER:
                    fill = PAPER; hover = RED_SOFT; text = RED; stroke = RED_LIGHT; break;
                case GHOST:
                    fill = IVORY_DEEP; hover = LINE_STRONG; text = INK; stroke = LINE; break;
                default:
                    fill = PAPER; hover = RED_SOFT; text = INK; stroke = LINE_STRONG;
            }
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(BODY_BOLD);
            setForeground(text);
            setBorder(new EmptyBorder(9, 16, 9, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { over = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Color bg = over && isEnabled() ? hover : (isEnabled() ? fill : IVORY_DEEP);
            paintRounded(g, 0, 0, getWidth(), getHeight(), 10, bg, isEnabled() ? stroke : LINE);
            if (hasFocus() && isEnabled())
                paintRounded(g, 2, 2, getWidth() - 4, getHeight() - 4, 9, null, RED_LIGHT);
            super.paintComponent(g);
        }
    }

    public static class RoundField extends JTextField {
        private final String placeholder;

        public RoundField(String placeholder, int columns) {
            super(columns);
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            setFont(BODY);
            setCaretColor(RED);
        }

        @Override protected void paintComponent(Graphics g) {
            paintField(g, this);
            super.paintComponent(g);
            if (getText().isEmpty() && !hasFocus() && placeholder != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(MUTED);
                g2.setFont(BODY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(placeholder, 14, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }
    }

    public static class RoundPasswordField extends JPasswordField {
        public RoundPasswordField() {
            setOpaque(false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            setFont(BODY);
            setCaretColor(RED);
        }

        @Override protected void paintComponent(Graphics g) {
            paintField(g, this);
            super.paintComponent(g);
        }
    }

    public static class Badge extends JLabel {
        private Color bg, fg;

        public Badge(String text, Color bg, Color fg) {
            super(text, CENTER);
            this.bg = bg;
            this.fg = fg;
            setOpaque(false);
            setFont(LABEL);
            setForeground(fg);
            setBorder(new EmptyBorder(5, 12, 5, 12));
        }

        public void setColors(Color bg, Color fg) {
            this.bg = bg;
            this.fg = fg;
            setForeground(fg);
            repaint();
        }

        protected Color fill() { return bg; }

        @Override protected void paintComponent(Graphics g) {
            paintRounded(g, 0, 0, getWidth(), getHeight(), getHeight() / 2, fill(), null);
            super.paintComponent(g);
        }
    }

    public static class ActionBadge extends Badge {
        private Color hoverBg;
        private Runnable action;
        private boolean over;

        public ActionBadge(String text, Color bg, Color fg, Color hoverBg) {
            super(text, bg, fg);
            this.hoverBg = hoverBg;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { over = false; repaint(); }
                @Override public void mouseReleased(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e) && action != null) action.run();
                }
            });
        }

        public void setColors(Color bg, Color fg, Color hoverBg) {
            super.setColors(bg, fg);
            this.hoverBg = hoverBg;
        }

        public void setAction(Runnable action) { this.action = action; }

        @Override protected Color fill() { return over ? hoverBg : super.fill(); }
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static JComponent messageContent(String text) {
        JLabel label = new JLabel("<html><body style='width:360px;font-family:Segoe UI;font-size:13px;color:#2C2423'>"
                + escape(text).replace("\n", "<br>") + "</body></html>");
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));
        panel.add(label);
        return panel;
    }

    public static void message(Component parent, String title, String text) {
        JOptionPane.showMessageDialog(parent, messageContent(text), title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String title, String text) {
        JOptionPane.showMessageDialog(parent, messageContent(text), title, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String title, String text) {
        return JOptionPane.showConfirmDialog(parent, messageContent(text), title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static Integer seats(Component parent, String movieTitle, double price) {
        SpinnerNumberModel model = new SpinnerNumberModel(2, 1, 10, 1);
        JSpinner spinner = new JSpinner(model);
        spinner.setFont(BODY_BOLD);
        JLabel total = new JLabel();
        total.setFont(BODY_BOLD);
        total.setForeground(RED);
        Runnable update = () -> total.setText("Total: Rs " + (model.getNumber().intValue() * price));
        update.run();
        spinner.addChangeListener(e -> update.run());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Movie:"), c);
        c.gridx = 1;
        form.add(new JLabel(movieTitle), c);
        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Seats (1 to 10):"), c);
        c.gridx = 1;
        form.add(spinner, c);
        c.gridx = 1; c.gridy = 2;
        form.add(total, c);

        return JOptionPane.showConfirmDialog(parent, form, "Book tickets",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.OK_OPTION
                ? model.getNumber().intValue() : null;
    }

    public static String[] movieForm(Component parent, String[] initial) {
        String[] labels = {"Title", "Description", "Genre", "Date (YYYY-MM-DD)", "Price (Rs)"};
        JTextField[] fields = new JTextField[5];
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        for (int i = 0; i < 5; i++) {
            fields[i] = new RoundField("", 22);
            fields[i].setText(initial[i]);
            form.add(Theme.caption(labels[i]));
            form.add(fields[i]);
        }
        if (JOptionPane.showConfirmDialog(parent, form, "Movie details",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.OK_OPTION) return null;
        String[] values = new String[5];
        for (int i = 0; i < 5; i++) values[i] = fields[i].getText().trim();
        return values;
    }
}
