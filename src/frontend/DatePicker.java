package frontend;

import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class DatePicker extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private LocalDate selected = LocalDate.now().plusDays(1);
    private YearMonth shown = YearMonth.from(selected);
    private final JPopupMenu popup = new JPopupMenu();
    private final JButton field;

    public DatePicker() {
        super(new BorderLayout());
        setOpaque(false);

        // The box that shows the chosen date, with a small arrow on the right
        field = new JButton(selected.format(FMT)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.MUTED);
                int x = getWidth() - 28, y = getHeight() / 2 - 3;
                g2.fillPolygon(new int[]{x, x + 12, x + 6}, new int[]{y, y, y + 7}, 3);
                g2.dispose();
            }
        };
        field.setFont(Theme.BODY);
        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.BACKGROUND);
        field.setHorizontalAlignment(SwingConstants.LEFT);
        field.setFocusPainted(false);
        field.setContentAreaFilled(false);
        field.setOpaque(true);
        field.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        field.setToolTipText("Click to open the calendar");
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(9, 12, 9, 40)));
        field.addActionListener(e -> open());
        add(field, BorderLayout.CENTER);
    }

    public LocalDate getDate() {
        return selected;
    }

    public String getText() {
        return selected.format(FMT);
    }

    private void open() {
        shown = YearMonth.from(selected);
        buildCalendar();
        popup.show(field, 0, field.getHeight() + 4);
    }

    // Draws the month shown in the popup
    private void buildCalendar() {
        popup.removeAll();
        popup.setBackground(Theme.CARD);
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel box = new JPanel(new BorderLayout(0, 10));
        box.setBackground(Theme.CARD);
        box.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        box.setPreferredSize(new Dimension(330, 340));

        // top row:  <   Month Year   >
        JButton prev = UI.button("<", UI.SECONDARY);
        JButton next = UI.button(">", UI.SECONDARY);
        prev.setEnabled(shown.isAfter(YearMonth.now()));   // cannot go before this month
        prev.addActionListener(e -> {
            shown = shown.minusMonths(1);
            buildCalendar();
        });
        next.addActionListener(e -> {
            shown = shown.plusMonths(1);
            buildCalendar();
        });
        JLabel title = UI.label(shown.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + " " + shown.getYear(), Theme.BOLD, Theme.WALNUT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(prev, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);
        top.add(next, BorderLayout.EAST);
        box.add(top, BorderLayout.NORTH);

        // 7 columns (Mon to Sun): weekday names, then the days
        JPanel grid = new JPanel(new GridLayout(7, 7, 4, 4));
        grid.setOpaque(false);
        for (int i = 1; i <= 7; i++) {
            JLabel d = UI.label(DayOfWeek.of(i).getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    Theme.SMALL, Theme.MUTED);
            d.setHorizontalAlignment(SwingConstants.CENTER);
            grid.add(d);
        }
        int offset = shown.atDay(1).getDayOfWeek().getValue() - 1;   // blanks before the 1st
        for (int i = 0; i < offset; i++) grid.add(new JLabel(""));
        for (int day = 1; day <= shown.lengthOfMonth(); day++) grid.add(dayButton(shown.atDay(day)));
        while (grid.getComponentCount() < 49) grid.add(new JLabel(""));
        box.add(grid, BorderLayout.CENTER);

        popup.add(box);
        popup.revalidate();
        popup.pack();
        popup.repaint();
    }

    private JButton dayButton(LocalDate date) {
        boolean past = date.isBefore(LocalDate.now());
        boolean isSelected = date.equals(selected);
        boolean isToday = date.equals(LocalDate.now());

        JButton b = new JButton(String.valueOf(date.getDayOfMonth())) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SAGE);
                if (isSelected) {
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                } else if (isToday) {
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(Theme.BODY);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setForeground(isSelected ? Theme.ON_SAGE : Theme.TEXT);
        if (past) {
            b.setEnabled(false);
        } else {
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> {
                selected = date;
                field.setText(date.format(FMT));
                popup.setVisible(false);
            });
        }
        return b;
    }
}