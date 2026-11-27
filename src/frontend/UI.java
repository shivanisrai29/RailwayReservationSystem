package frontend;

import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UI {

    public static final int PRIMARY = 0, SECONDARY = 1, DANGER = 2, NAV = 3, NAV_ACTIVE = 4;

    // ---------- layout helpers ----------

    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JPanel vbox() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    // Adds a component to a vertical box, left aligned, with a gap above it
    public static void put(JPanel box, JComponent c, int gap) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (gap > 0) box.add(Box.createVerticalStrut(gap));
        box.add(c);
    }

    // Stops a component from stretching taller than it needs to be
    public static <T extends JComponent> T fixHeight(T c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    // Lines stacked and vertically centred (used inside list rows)
    public static JPanel cell(JComponent... lines) {
        JPanel p = vbox();
        p.add(Box.createVerticalGlue());
        for (int i = 0; i < lines.length; i++) {
            lines[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            if (i > 0) p.add(Box.createVerticalStrut(3));
            p.add(lines[i]);
        }
        p.add(Box.createVerticalGlue());
        return p;
    }

    // ---------- text ----------

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = vbox();
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        put(p, label(title, Theme.TITLE, Theme.WALNUT), 0);
        put(p, label(subtitle, Theme.BODY, Theme.MUTED), 4);
        return p;
    }

    // Shows 'Search > Trains > Seats > Passengers > Confirm' with the current step in bold
    public static JLabel stepper(int current) {
        String[] steps = {"Search", "Trains", "Seats", "Passengers", "Confirm"};
        StringBuilder sb = new StringBuilder("<html>");
        for (int i = 0; i < steps.length; i++) {
            String color = i <= current ? hex(Theme.WALNUT) : hex(Theme.MUTED);
            String text = i == current ? "<b>" + steps[i] + "</b>" : steps[i];
            sb.append("<font color='").append(color).append("'>").append(text).append("</font>");
            if (i < steps.length - 1) {
                sb.append("<font color='").append(hex(Theme.MUTED)).append("'> &nbsp;&gt;&nbsp; </font>");
            }
        }
        JLabel l = new JLabel(sb.append("</html>").toString());
        l.setFont(Theme.BODY);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        return l;
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    public static String titleCase(String s) {
        StringBuilder sb = new StringBuilder();
        for (String w : s.trim().split(" ")) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    // ---------- cards and backgrounds ----------

    // Rounded ivory card with a soft shadow
    public static class Card extends JPanel {
        public Card(LayoutManager layout, int pad) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(pad, pad, pad + 4, pad + 4));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 4, h = getHeight() - 4;
            g2.setColor(new Color(0, 0, 0, Theme.dark ? 70 : 20));
            g2.fillRoundRect(3, 4, w, h, 22, 22);
            g2.setColor(Theme.CARD);
            g2.fillRoundRect(0, 0, w, h, 22, 22);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 22, 22);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // The lively background: gradient plus soft circles
    public static class Backdrop extends JPanel {
        public Backdrop(LayoutManager layout) {
            super(layout);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Theme.BACKGROUND, w, h, Theme.BACKGROUND_2));
            g2.fillRect(0, 0, w, h);
            Color s = Theme.SAGE, k = Theme.WALNUT;
            g2.setColor(new Color(s.getRed(), s.getGreen(), s.getBlue(), Theme.dark ? 28 : 45));
            g2.fillOval(w - 380, -160, 520, 520);
            g2.fillOval(-180, h - 260, 420, 420);
            g2.setColor(new Color(k.getRed(), k.getGreen(), k.getBlue(), Theme.dark ? 14 : 18));
            g2.fillOval(w / 2 - 100, h - 120, 360, 360);
            g2.dispose();
        }
    }

    public static JComponent divider() {
        JPanel d = new JPanel();
        d.setBackground(Theme.BORDER);
        d.setPreferredSize(new Dimension(1, 1));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return d;
    }

    // ---------- buttons ----------

    public static JButton button(String text, int style) {
        return new RoundButton(text, style);
    }

    private static class RoundButton extends JButton {
        private final int style;
        private boolean hover;

        RoundButton(String text, int style) {
            super(text);
            this.style = style;
            boolean nav = style == NAV || style == NAV_ACTIVE;
            setFont(Theme.BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, nav ? 16 : 24, 11, nav ? 16 : 24));
            if (nav) setHorizontalAlignment(SwingConstants.LEFT);
            switch (style) {
                case PRIMARY:
                case NAV_ACTIVE:
                    setForeground(Theme.ON_SAGE);
                    break;
                case DANGER:
                case NAV:
                    setForeground(Theme.TEXT);
                    break;
                default:
                    setForeground(Theme.WALNUT);
            }
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = null;
            switch (style) {
                case PRIMARY:
                case NAV_ACTIVE:
                    bg = hover ? Theme.SAGE.darker() : Theme.SAGE;
                    break;
                case DANGER:
                    bg = hover ? Theme.LIGHT_PINK.darker() : Theme.LIGHT_PINK;
                    break;
                case SECONDARY:
                    bg = hover ? Theme.BACKGROUND_2 : Theme.CARD;
                    break;
                default:
                    if (hover) bg = Theme.BACKGROUND_2;
            }
            if (bg != null) {
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
            if (style == SECONDARY) {
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- form fields ----------

    public static void styleField(JTextField f) {
        f.setFont(Theme.BODY);
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.TEXT);
        f.setBackground(Theme.BACKGROUND);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
    }

    public static JTextField field() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    public static JPasswordField password() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    public static JComboBox<String> combo(String... items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(Theme.BODY);
        c.setForeground(Theme.TEXT);
        c.setBackground(Theme.BACKGROUND);
        c.setPreferredSize(new Dimension(120, 40));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setBackground(selected ? Theme.SAGE : Theme.CARD);
                setForeground(selected ? Theme.ON_SAGE : Theme.TEXT);
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return this;
            }
        });
        return c;
    }

    // A small caption above a field
    public static JPanel labeled(String text, JComponent comp) {
        JPanel p = vbox();
        put(p, label(text, Theme.SMALL.deriveFont(Font.BOLD), Theme.MUTED), 0);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp.getPreferredSize().height));
        put(p, comp, 5);
        return p;
    }

    // 'Label ............ Value' line
    public static JPanel infoRow(String key, String value) {
        JPanel p = panel(new BorderLayout(12, 0));
        p.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        p.add(label(key, Theme.BODY, Theme.MUTED), BorderLayout.WEST);
        JLabel v = label(value, Theme.BOLD, Theme.TEXT);
        v.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    // ---------- small widgets ----------

    public static Card statCard(String value, String text) {
        Card c = new Card(new BorderLayout(0, 4), 22);
        c.add(label(value, Theme.TITLE, Theme.WALNUT), BorderLayout.NORTH);
        c.add(label(text, Theme.BODY, Theme.MUTED), BorderLayout.CENTER);
        return c;
    }

    public static JLabel chip(String text, boolean good) {
        JLabel l = label(text, Theme.SMALL.deriveFont(Font.BOLD), good ? Theme.ON_SAGE : Theme.TEXT);
        l.setOpaque(true);
        l.setBackground(good ? Theme.SAGE : Theme.LIGHT_PINK);
        l.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        return l;
    }

    public static JComponent avatar(String name, int size) {
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SAGE);
                g2.fillOval(0, 0, size, size);
                g2.setColor(Theme.ON_SAGE);
                g2.setFont(new Font("SansSerif", Font.BOLD, size / 2));
                String s = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(s, (size - fm.stringWidth(s)) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        c.setMaximumSize(new Dimension(size, size));
        return c;
    }

    // The Light / Dark switch shown at the top right of every screen
    public static JComponent themeToggle() {
        JComponent sw = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.dark ? Theme.SAGE : Theme.WALNUT);
                g2.fillRoundRect(0, 0, 56, 28, 28, 28);
                g2.setColor(Theme.IVORY);
                g2.fillOval(Theme.dark ? 30 : 2, 2, 24, 24);
                g2.dispose();
            }
        };
        sw.setPreferredSize(new Dimension(56, 28));
        sw.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sw.setToolTipText("Switch between light and dark theme");
        sw.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                AppWindow.toggleTheme();
            }
        });
        JPanel row = panel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.add(label(Theme.dark ? "Dark mode" : "Light mode", Theme.BOLD, Theme.WALNUT));
        row.add(sw);
        return row;
    }

    // ---------- dialogs ----------

    public static void warn(String message) {
        JOptionPane.showMessageDialog(AppWindow.getFrame(), message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(String message) {
        JOptionPane.showMessageDialog(AppWindow.getFrame(), message, "Railway Reservation System", JOptionPane.INFORMATION_MESSAGE);
    }
}