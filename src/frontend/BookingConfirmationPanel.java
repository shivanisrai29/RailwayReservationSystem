package frontend;

import model.Booking;
import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class BookingConfirmationPanel extends JPanel {

    public BookingConfirmationPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        Booking b = Session.lastBooking;
        boolean ok = b.status.equals("CONFIRMED");

        UI.put(this, UI.pageHeader(ok ? "Booking Confirmed" : "Booking Cancelled",
                ok ? "Your ticket is booked. Have a pleasant journey!" : "This booking has been cancelled."), 0);
        UI.put(this, UI.stepper(4), 0);

        // ----- PNR banner -----
        UI.Card top = new UI.Card(new BorderLayout(), 24);
        top.add(UI.cell(UI.label("PNR NUMBER", Theme.SMALL, Theme.MUTED),
                UI.label(b.pnr, Theme.TITLE, Theme.WALNUT)), BorderLayout.WEST);
        JPanel chipWrap = UI.panel(new GridBagLayout());
        chipWrap.add(UI.chip(b.status, ok));
        top.add(chipWrap, BorderLayout.EAST);
        UI.put(this, UI.fixHeight(top), 0);

        // ----- journey + passengers side by side -----
        UI.Card journey = new UI.Card(null, 24);
        journey.setLayout(new BoxLayout(journey, BoxLayout.Y_AXIS));
        UI.put(journey, UI.label("Journey details", Theme.HEADING, Theme.WALNUT), 0);
        UI.put(journey, UI.divider(), 12);
        UI.put(journey, UI.infoRow("Train", b.trainName + " (" + b.trainNumber + ")"), 6);
        UI.put(journey, UI.infoRow("From", b.source), 0);
        UI.put(journey, UI.infoRow("To", b.destination), 0);
        UI.put(journey, UI.infoRow("Date", b.date), 0);
        UI.put(journey, UI.infoRow("Departure", b.departure), 0);
        UI.put(journey, UI.infoRow("Arrival", b.arrival), 0);

        UI.Card pax = new UI.Card(null, 24);
        pax.setLayout(new BoxLayout(pax, BoxLayout.Y_AXIS));
        UI.put(pax, UI.label("Passengers and fare", Theme.HEADING, Theme.WALNUT), 0);
        UI.put(pax, UI.divider(), 12);
        boolean first = true;
        for (String[] p : b.passengers) {
            UI.put(pax, UI.infoRow(p[1] + "  (" + p[2] + ", " + p[3] + ")", "Seat " + p[0]), first ? 6 : 0);
            first = false;
        }
        UI.put(pax, UI.divider(), 10);
        UI.put(pax, UI.infoRow("Total fare", "Rs. " + b.total), 6);

        JPanel two = UI.panel(new GridLayout(1, 2, 18, 0));
        two.add(journey);
        two.add(pax);
        UI.put(this, UI.fixHeight(two), 18);

        // ----- buttons -----
        JPanel buttons = UI.panel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        JButton bookings = UI.button("View My Bookings", UI.PRIMARY);
        JButton home = UI.button("Back to Home", UI.SECONDARY);
        bookings.addActionListener(e -> AppWindow.showBookings());
        home.addActionListener(e -> AppWindow.showHome());
        buttons.add(bookings);
        buttons.add(home);
        UI.put(this, UI.fixHeight(buttons), 20);
    }
}