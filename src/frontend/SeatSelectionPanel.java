package frontend;

import model.Booking;
import utils.SampleData;
import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class SeatSelectionPanel extends JPanel {

    private static final int MAX_SEATS = 6;
    private static final String[] LAYOUT = {"A", "B", "-", "C", "D"};   // '-' is the aisle

    private final Set<String> booked;
    private final List<String> chosen = new ArrayList<>();
    private final JLabel seatsValue = UI.label("None selected", Theme.BOLD, Theme.TEXT);
    private final JLabel totalValue = UI.label("Rs. 0", Theme.TITLE, Theme.WALNUT);

    public SeatSelectionPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(20, 0));

        booked = SampleData.bookedSeats(Session.train.number, Session.date);
        for (Booking b : Session.bookings) {
            if (b.status.equals("CONFIRMED") && b.trainNumber.equals(Session.train.number)
                    && b.date.equals(Session.date)) {
                for (String[] p : b.passengers) booked.add(p[0]);
            }
        }

        JPanel top = UI.vbox();
        UI.put(top, UI.pageHeader("Choose your seats", Session.train.name + " (" + Session.train.number
                + ")   |   " + Session.source + " to " + Session.destination + "   |   " + Session.date), 0);
        UI.put(top, UI.stepper(2), 0);
        add(top, BorderLayout.NORTH);

        UI.Card coach = new UI.Card(new BorderLayout(0, 18), 26);
        JPanel title = UI.vbox();
        UI.put(title, UI.label("Coach C1   |   Chair Car", Theme.HEADING, Theme.WALNUT), 0);
        UI.put(title, UI.label("Tap a seat to select or deselect it. You can book up to " + MAX_SEATS + " seats.",
                Theme.BODY, Theme.MUTED), 4);
        coach.add(title, BorderLayout.NORTH);
        coach.add(buildGrid(), BorderLayout.CENTER);
        coach.add(buildLegend(), BorderLayout.SOUTH);
        add(coach, BorderLayout.CENTER);

        add(buildSummary(), BorderLayout.EAST);
        refresh();
    }

    // 6 rows x 9 columns: header row, A, B, aisle, C, D. First column holds the row letters.
    private JPanel buildGrid() {
        JPanel grid = UI.panel(new GridLayout(6, 9, 8, 8));
        grid.add(new JLabel(""));
        for (int r = 1; r <= 8; r++) grid.add(centered(String.valueOf(r)));

        for (String letter : LAYOUT) {
            if (letter.equals("-")) {
                for (int c = 0; c < 9; c++) grid.add(c == 4 ? centered("aisle") : new JLabel(""));
                continue;
            }
            grid.add(centered(letter));
            for (int r = 1; r <= 8; r++) {
                String id = r + letter;
                grid.add(new SeatButton(id, booked.contains(id)));
            }
        }
        return grid;
    }

    private JLabel centered(String text) {
        JLabel l = UI.label(text, Theme.BOLD, Theme.MUTED);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private JPanel buildLegend() {
        JPanel p = UI.panel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        p.add(legendItem(Theme.SAGE, "Available"));
        p.add(legendItem(Theme.DARK_GREEN, "Selected"));
        p.add(legendItem(Theme.LIGHT_PINK, "Booked"));
        return p;
    }

    private JPanel legendItem(Color color, String text) {
        JPanel item = UI.panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JPanel box = new JPanel();
        box.setBackground(color);
        box.setPreferredSize(new Dimension(18, 18));
        box.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        item.add(box);
        item.add(UI.label(text, Theme.SMALL, Theme.TEXT));
        return item;
    }

    private JPanel buildSummary() {
        UI.Card c = new UI.Card(null, 24) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(310, super.getPreferredSize().height);
            }
        };
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        UI.put(c, UI.label("Booking Summary", Theme.HEADING, Theme.WALNUT), 0);
        UI.put(c, UI.divider(), 12);
        UI.put(c, UI.infoRow("Train", Session.train.name), 6);
        UI.put(c, UI.infoRow("Route", Session.source + " to " + Session.destination), 0);
        UI.put(c, UI.infoRow("Date", Session.date), 0);
        UI.put(c, UI.infoRow("Fare per seat", "Rs. " + Session.train.fare), 0);
        UI.put(c, UI.divider(), 8);
        UI.put(c, UI.label("Selected seats", Theme.SMALL, Theme.MUTED), 14);
        UI.put(c, seatsValue, 4);
        UI.put(c, UI.divider(), 14);
        UI.put(c, UI.label("Total fare", Theme.SMALL, Theme.MUTED), 14);
        UI.put(c, totalValue, 2);
        c.add(Box.createVerticalGlue());

        JButton next = UI.fixHeight(UI.button("Continue", UI.PRIMARY));
        next.addActionListener(e -> onContinue());
        JButton back = UI.fixHeight(UI.button("Back to Trains", UI.SECONDARY));
        back.addActionListener(e -> AppWindow.showAvailable());
        UI.put(c, next, 22);
        UI.put(c, back, 10);
        return c;
    }

    private void refresh() {
        Collections.sort(chosen);
        seatsValue.setText(chosen.isEmpty() ? "None selected"
                : "<html><body style='width:210px'>" + String.join(", ", chosen) + "</body></html>");
        totalValue.setText("Rs. " + chosen.size() * Session.train.fare);
    }

    private void onContinue() {
        if (chosen.isEmpty()) {
            UI.warn("Please select at least one seat.");
            return;
        }
        Session.seats = new ArrayList<>(chosen);
        Session.total = chosen.size() * Session.train.fare;
        AppWindow.showPassengers();
    }

    // One clickable seat. It draws itself green, dark green or pink.
    private class SeatButton extends JButton {
        private final String id;
        private final boolean isBooked;
        private boolean selected = false;

        SeatButton(String id, boolean isBooked) {
            super(id);
            this.id = id;
            this.isBooked = isBooked;
            setFont(Theme.BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setPreferredSize(new Dimension(46, 40));
            if (isBooked) {
                setForeground(Theme.MUTED);
            } else {
                setForeground(Theme.ON_SAGE);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addActionListener(e -> toggle());
            }
        }

        private void toggle() {
            if (!selected && chosen.size() >= MAX_SEATS) {
                UI.warn("You can book at most " + MAX_SEATS + " seats at a time.");
                return;
            }
            selected = !selected;
            if (selected) chosen.add(id); else chosen.remove(id);
            setForeground(selected ? Theme.IVORY : Theme.ON_SAGE);
            repaint();
            refresh();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isBooked ? Theme.LIGHT_PINK : selected ? Theme.DARK_GREEN : Theme.SAGE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}