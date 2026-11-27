package frontend;

import model.Train;
import utils.SampleData;
import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class AvailableTrainsPanel extends JPanel {

    public AvailableTrainsPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        UI.put(this, UI.pageHeader(Session.source + " to " + Session.destination,
                "Journey date: " + Session.date), 0);
        UI.put(this, UI.stepper(1), 0);
        UI.put(this, UI.label("Sample timetable for demonstration. These are not live railway schedules.",
                Theme.SMALL, Theme.MUTED), 0);

        for (Train t : SampleData.trainsFor(Session.source, Session.destination)) {
            UI.put(this, trainRow(t), 12);
        }

        JButton back = UI.button("Back to Search", UI.SECONDARY);
        back.addActionListener(e -> AppWindow.showSearch());
        UI.put(this, back, 22);
    }

    private JPanel trainRow(Train t) {
        UI.Card row = new UI.Card(new GridLayout(1, 4, 16, 0), 20);

        row.add(UI.cell(
                UI.label(t.name, Theme.BOLD.deriveFont(17f), Theme.WALNUT),
                UI.label("Train no. " + t.number + "   |   Daily", Theme.BODY, Theme.MUTED)));

        row.add(UI.cell(
                UI.label(t.departure + "   ->   " + t.arrival, Theme.HEADING, Theme.TEXT),
                UI.label(t.duration + " journey", Theme.BODY, Theme.MUTED)));

        row.add(UI.cell(
                UI.label("Rs. " + t.fare, Theme.HEADING, Theme.TEXT),
                UI.label("per seat", Theme.BODY, Theme.MUTED)));

        JButton select = UI.button("Select Train", UI.PRIMARY);
        select.addActionListener(e -> {
            Session.train = t;
            Session.seats = new ArrayList<>();
            AppWindow.showSeats();
        });
        JPanel right = UI.panel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.weightx = 1;
        g.anchor = GridBagConstraints.EAST;
        right.add(select, g);
        row.add(right);

        return UI.fixHeight(row);
    }
}