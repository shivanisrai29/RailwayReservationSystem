package frontend;

import model.Booking;
import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class HomePanel extends JPanel {

    public HomePanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        String first = Session.fullName.isEmpty() ? "Traveller" : Session.fullName.split(" ")[0];
        UI.put(this, UI.pageHeader("Welcome, " + first, "Plan your next journey in just a few clicks."), 0);

        // ----- quick search: station dropdowns + calendar -----
        UI.Card search = new UI.Card(new BorderLayout(0, 16), 24);
        search.add(UI.label("Quick Search", Theme.HEADING, Theme.WALNUT), BorderLayout.NORTH);

        JComboBox<String> from = StationPicker.create();
        JComboBox<String> to = StationPicker.create();
        DatePicker date = new DatePicker();
        JButton go = UI.button("Search Trains", UI.PRIMARY);
        go.addActionListener(e -> SearchPanel.search(
                StationPicker.value(from), StationPicker.value(to), date.getText()));
        JPanel goWrap = UI.panel(new BorderLayout());
        goWrap.add(go, BorderLayout.SOUTH);          // sits level with the bottom of the fields

        JPanel row = UI.panel(new GridLayout(1, 4, 16, 0));
        row.add(UI.labeled("From", from));
        row.add(UI.labeled("To", to));
        row.add(UI.labeled("Journey date", date));
        row.add(goWrap);
        search.add(row, BorderLayout.CENTER);
        UI.put(this, UI.fixHeight(search), 8);

        // ----- numbers -----
        int confirmed = 0, cancelled = 0, spent = 0;
        for (Booking b : Session.bookings) {
            if (b.status.equals("CONFIRMED")) {
                confirmed++;
                spent += b.total;
            } else {
                cancelled++;
            }
        }
        JPanel stats = UI.panel(new GridLayout(1, 3, 16, 0));
        stats.add(UI.statCard(String.valueOf(confirmed), "Confirmed bookings"));
        stats.add(UI.statCard(String.valueOf(cancelled), "Cancelled bookings"));
        stats.add(UI.statCard("Rs. " + spent, "Total spent"));
        UI.put(this, UI.fixHeight(stats), 18);

        // ----- quick actions -----
        UI.put(this, UI.label("Quick Actions", Theme.HEADING, Theme.WALNUT), 26);
        JPanel actions = UI.panel(new GridLayout(1, 3, 16, 0));
        actions.add(actionCard("Search Trains", "Find trains between any two stations.", "Search", AppWindow::showSearch));
        actions.add(actionCard("My Bookings", "View your tickets or cancel a booking.", "Open", AppWindow::showBookings));
        actions.add(actionCard("My Profile", "See your account details and trip summary.", "Open", AppWindow::showProfile));
        UI.put(this, UI.fixHeight(actions), 12);
    }

    private JPanel actionCard(String title, String text, String buttonText, Runnable action) {
        UI.Card c = new UI.Card(new BorderLayout(0, 14), 22);
        JPanel top = UI.vbox();
        UI.put(top, UI.label(title, Theme.HEADING, Theme.WALNUT), 0);
        UI.put(top, UI.label("<html><body style='width:190px'>" + text + "</body></html>", Theme.BODY, Theme.MUTED), 6);
        c.add(top, BorderLayout.CENTER);

        JButton b = UI.button(buttonText, UI.PRIMARY);
        b.addActionListener(e -> action.run());
        JPanel wrap = UI.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrap.add(b);
        c.add(wrap, BorderLayout.SOUTH);
        return c;
    }
}