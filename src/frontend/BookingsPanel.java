package frontend;

import model.Booking;
import utils.Session;
import utils.Theme;
import backend.BookingHistoryService;
import backend.CancellationService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class BookingsPanel extends JPanel {

    public BookingsPanel() {

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        loadBookings();

        int n = Session.bookings.size();

        UI.put(this, UI.pageHeader(
                "My Bookings",
                n == 0
                ? "You have no bookings yet."
                : n + " booking(s) found, newest first."
        ), 0);

        if (n == 0) {

            UI.Card empty = new UI.Card(
                    new BorderLayout(0, 16), 30);

            empty.add(UI.label(
                    "Nothing here yet. Your tickets will appear here after you book.",
                    Theme.BODY, Theme.MUTED),
                    BorderLayout.NORTH);

            JButton search = UI.button(
                    "Search Trains", UI.PRIMARY);

            search.addActionListener(
                    e -> AppWindow.showSearch());

            JPanel wrap = UI.panel(
                    new FlowLayout(FlowLayout.LEFT, 0, 0));

            wrap.add(search);

            empty.add(wrap, BorderLayout.SOUTH);

            UI.put(this, UI.fixHeight(empty), 4);

            return;
        }

        for (Booking b : Session.bookings) {
            UI.put(this, bookingRow(b), 12);
        }
    }

    // Fetch booking history from MySQL
    private void loadBookings() {

        try {

            BookingHistoryService service =
                    new BookingHistoryService();

            List<Booking> history =
                    service.getBookingHistory(Session.userId);

            Session.bookings.clear();
            Session.bookings.addAll(history);

        } catch (SQLException ex) {

            ex.printStackTrace();

            UI.warn(
                    "Unable to load booking history. Please check the database."
            );
        }
    }

    private JPanel bookingRow(Booking b) {

        boolean confirmed =
                "CONFIRMED".equalsIgnoreCase(b.status);

        UI.Card row = new UI.Card(
                new GridLayout(1, 4, 16, 0), 20);

        row.add(UI.cell(
                UI.label(b.trainName,
                        Theme.BOLD.deriveFont(17f), Theme.WALNUT),

                UI.label(b.source + " to " + b.destination,
                        Theme.BODY, Theme.TEXT),

                UI.label(b.date + "   |   " + b.departure,
                        Theme.BODY, Theme.MUTED)
        ));

        row.add(UI.cell(
                UI.label("PNR " + b.pnr,
                        Theme.BOLD, Theme.TEXT),

                UI.label("Seats: " + b.seatList(),
                        Theme.BODY, Theme.MUTED)
        ));

        row.add(UI.cell(
                UI.label("Rs. " + b.total,
                        Theme.HEADING, Theme.TEXT),

                UI.chip(b.status, confirmed)
        ));

        JButton view = UI.button(
                "View Ticket", UI.SECONDARY);

        view.addActionListener(e -> {
            Session.lastBooking = b;
            AppWindow.showConfirmation();
        });

        JPanel buttons = UI.panel(
                new GridLayout(0, 1, 0, 8));

        buttons.add(view);

        if (confirmed) {

            JButton cancel = UI.button(
                    "Cancel Booking", UI.DANGER);

            cancel.addActionListener(e -> cancel(b));

            buttons.add(cancel);
        }

        JPanel right = UI.panel(
                new GridBagLayout());

        GridBagConstraints g =
                new GridBagConstraints();

        g.weightx = 1;
        g.anchor = GridBagConstraints.EAST;

        right.add(buttons, g);

        row.add(right);

        return UI.fixHeight(row);
    }

    // Cancel booking in MySQL
    private void cancel(Booking b) {

        int answer = JOptionPane.showConfirmDialog(
                AppWindow.getFrame(),
                "Cancel booking " + b.pnr
                        + "? This cannot be undone.",
                "Cancel Booking",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer == JOptionPane.YES_OPTION) {

            try {

                CancellationService service =
                        new CancellationService();

                boolean cancelled =
                        service.cancelBooking(
                                b.pnr, Session.userId);

                if (cancelled) {

                    UI.info("Booking cancelled successfully!");

                } else {

                    UI.warn(
                            "Booking could not be cancelled. "
                            + "It may already be cancelled."
                    );
                }

                AppWindow.showBookings();

            } catch (SQLException ex) {

                ex.printStackTrace();

                UI.warn(
                        "Cancellation failed. Please check the database."
                );
            }
        }
    }
}