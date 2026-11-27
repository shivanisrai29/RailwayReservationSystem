package frontend;

import model.Booking;
import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class ProfilePanel extends JPanel {

    public ProfilePanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        UI.put(this, UI.pageHeader("My Profile", "Your account details and trip summary."), 0);

        UI.Card card = new UI.Card(new BorderLayout(26, 0), 28);
        card.add(UI.avatar(Session.fullName, 90), BorderLayout.WEST);

        JPanel info = UI.vbox();
        UI.put(info, UI.label(Session.fullName, Theme.TITLE, Theme.WALNUT), 0);
        UI.put(info, UI.label("@" + Session.username, Theme.BODY, Theme.MUTED), 2);
        UI.put(info, UI.divider(), 16);
        UI.put(info, UI.infoRow("Full name", Session.fullName), 6);
        UI.put(info, UI.infoRow("Username", Session.username), 0);
        UI.put(info, UI.infoRow("Email", Session.email), 0);
        card.add(info, BorderLayout.CENTER);
        UI.put(this, UI.fixHeight(card), 4);

        int confirmed = 0, cancelled = 0;
        for (Booking b : Session.bookings) {
            if (b.status.equals("CONFIRMED")) confirmed++; else cancelled++;
        }
        JPanel stats = UI.panel(new GridLayout(1, 3, 16, 0));
        stats.add(UI.statCard(String.valueOf(Session.bookings.size()), "Total bookings"));
        stats.add(UI.statCard(String.valueOf(confirmed), "Confirmed"));
        stats.add(UI.statCard(String.valueOf(cancelled), "Cancelled"));
        UI.put(this, UI.fixHeight(stats), 18);

        UI.Card tip = new UI.Card(new BorderLayout(), 22);
        tip.add(UI.label("Appearance: use the Light / Dark switch at the top right of the window.",
                Theme.BODY, Theme.MUTED), BorderLayout.CENTER);
        UI.put(this, UI.fixHeight(tip), 18);
    }
}