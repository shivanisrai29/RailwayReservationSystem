package frontend;

import model.Booking;
import utils.Session;
import utils.Theme;

import javax.swing.*;

import backend.BookingService;
import backend.PNRService;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PassengerDetailsPanel extends JPanel {

    private final List<JTextField> names = new ArrayList<>();
    private final List<JTextField> ages = new ArrayList<>();
    private final List<JComboBox<String>> genders = new ArrayList<>();
    private final JTextField phone = UI.field();
    private final JTextField email = UI.field();

    public PassengerDetailsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(20, 0));

        JPanel top = UI.vbox();
        UI.put(top, UI.pageHeader("Passenger details", Session.train.name + "   |   "
                + Session.source + " to " + Session.destination + "   |   " + Session.date), 0);
        UI.put(top, UI.stepper(3), 0);
        add(top, BorderLayout.NORTH);

        // ----- left column: passengers + contact -----
        UI.Card passengers = new UI.Card(null, 24);
        passengers.setLayout(new BoxLayout(passengers, BoxLayout.Y_AXIS));
        UI.put(passengers, UI.label("Travellers", Theme.HEADING, Theme.WALNUT), 0);
        UI.put(passengers, UI.label("Enter the details of each traveller, one row per seat.", Theme.BODY, Theme.MUTED), 4);
        for (String seat : Session.seats) {
            UI.put(passengers, UI.fixHeight(passengerRow(seat)), 16);
        }

        email.setText(Session.email);
        UI.Card contact = new UI.Card(null, 24);
        contact.setLayout(new BoxLayout(contact, BoxLayout.Y_AXIS));
        UI.put(contact, UI.label("Contact information", Theme.HEADING, Theme.WALNUT), 0);
        JPanel contactRow = UI.panel(new GridLayout(1, 2, 16, 0));
        contactRow.add(UI.labeled("Mobile number (10 digits)", phone));
        contactRow.add(UI.labeled("Email address", email));
        UI.put(contact, UI.fixHeight(contactRow), 14);

        JPanel left = UI.vbox();
        UI.put(left, UI.fixHeight(passengers), 0);
        UI.put(left, UI.fixHeight(contact), 18);
        add(left, BorderLayout.CENTER);

        add(buildSummary(), BorderLayout.EAST);
    }

    private JPanel passengerRow(String seat) {
        JTextField name = UI.field(), age = UI.field();
        JComboBox<String> gender = UI.combo("Male", "Female", "Other");
        names.add(name);
        ages.add(age);
        genders.add(gender);

        JLabel badge = UI.label(seat, Theme.HEADING, Theme.WALNUT);
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setPreferredSize(new Dimension(60, 40));

        JPanel row = UI.panel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.SOUTH;
        g.insets = new Insets(0, 0, 0, 12);
        g.gridy = 0;
        g.gridx = 0; g.weightx = 0;   row.add(badge, g);
        g.gridx = 1; g.weightx = 3;   row.add(UI.labeled("Full name", name), g);
        g.gridx = 2; g.weightx = 1;   row.add(UI.labeled("Age", age), g);
        g.gridx = 3; g.weightx = 1.5; g.insets = new Insets(0, 0, 0, 0);
        row.add(UI.labeled("Gender", gender), g);
        return row;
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
        UI.put(c, UI.infoRow("Seats", String.join(", ", Session.seats)), 0);
        UI.put(c, UI.divider(), 8);
        UI.put(c, UI.label("Total fare", Theme.SMALL, Theme.MUTED), 14);
        UI.put(c, UI.label("Rs. " + Session.total, Theme.TITLE, Theme.WALNUT), 2);
        UI.put(c, UI.label("Payment is simulated in this demo.", Theme.SMALL, Theme.MUTED), 8);
        c.add(Box.createVerticalGlue());

        JButton confirm = UI.fixHeight(UI.button("Confirm Booking", UI.PRIMARY));
        confirm.addActionListener(e -> onConfirm());
        JButton back = UI.fixHeight(UI.button("Back to Seats", UI.SECONDARY));
        back.addActionListener(e -> AppWindow.showSeats());
        UI.put(c, confirm, 22);
        UI.put(c, back, 10);
        return c;
    }

    private void onConfirm() {
    List<String[]> list = new ArrayList<>();

    for (int i = 0; i < Session.seats.size(); i++) {
        String name = names.get(i).getText().trim();
        String ageText = ages.get(i).getText().trim();

        if (!name.matches("[A-Za-z ]{2,40}")) {
            UI.warn("Traveller " + (i + 1)
                    + ": enter a valid name.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            age = -1;
        }

        if (age < 1 || age > 120) {
            UI.warn("Traveller " + (i + 1)
                    + ": enter an age between 1 and 120.");
            return;
        }

        list.add(new String[]{
                Session.seats.get(i),
                UI.titleCase(name),
                String.valueOf(age),
                (String) genders.get(i).getSelectedItem()
        });
    }

    if (!phone.getText().trim().matches("[6-9][0-9]{9}")) {
        UI.warn("Enter a valid 10-digit mobile number.");
        return;
    }

    if (!email.getText().trim().matches(
            "[A-Za-z0-9_.+-]+@[A-Za-z0-9-]+([.][A-Za-z0-9-]+)+")) {
        UI.warn("Enter a valid email address.");
        return;
    }

    try {
        PNRService pnrService = new PNRService();
        BookingService bookingService = new BookingService();

        String pnr = pnrService.generatePNR();

        Booking booking = new Booking(
                pnr,
                Session.train.number,
                Session.train.name,
                Session.source,
                Session.destination,
                Session.date,
                Session.train.departure,
                Session.train.arrival,
                list,
                Session.total
        );

        boolean saved = bookingService.saveBooking(
                booking, Session.userId
        );

        if (saved) {
            Session.bookings.add(0, booking);
            Session.lastBooking = booking;
            AppWindow.showConfirmation();
        }

    } catch (java.sql.SQLException ex) {
        ex.printStackTrace();
        UI.warn("Booking failed: " + ex.getMessage());
    }
    }
}