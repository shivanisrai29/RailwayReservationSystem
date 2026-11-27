package frontend;

import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SearchPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // These cities must also exist in utils/Stations.java
    private static final String[][] ROUTES = {
            {"Bengaluru", "Chennai"}, {"Mumbai", "Pune"}, {"Delhi", "Jaipur"},
            {"Hyderabad", "Bengaluru"}, {"Kolkata", "Patna"}, {"Pune", "Goa"}
    };

    // Validates the journey and moves to the Available Trains screen
    public static void search(String source, String destination, String dateText) {
        source = source.trim();
        destination = destination.trim();
        dateText = dateText.trim();

        if (source.isEmpty() || destination.isEmpty() || dateText.isEmpty()) {
            UI.warn("Please select the source station, the destination station and the journey date.");
            return;
        }
        if (source.equalsIgnoreCase(destination)) {
            UI.warn("Source and destination cannot be the same.");
            return;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(dateText, FMT);
        } catch (DateTimeParseException ex) {
            UI.warn("Please choose the journey date from the calendar.");
            return;
        }
        if (date.isBefore(LocalDate.now())) {
            UI.warn("The journey date cannot be in the past.");
            return;
        }
        Session.source = UI.titleCase(source);
        Session.destination = UI.titleCase(destination);
        Session.date = date.format(FMT);
        AppWindow.showAvailable();
    }

    public SearchPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        UI.put(this, UI.pageHeader("Search Trains", "Tell us where you are going and when."), 0);
        UI.put(this, UI.stepper(0), 0);

        JComboBox<String> from = StationPicker.create();
        JComboBox<String> to = StationPicker.create();
        DatePicker date = new DatePicker();

        UI.Card form = new UI.Card(new BorderLayout(0, 18), 26);
        form.add(UI.label("Journey details", Theme.HEADING, Theme.WALNUT), BorderLayout.NORTH);
        JPanel row = UI.panel(new GridLayout(1, 3, 16, 0));
        row.add(UI.labeled("From (source station)", from));
        row.add(UI.labeled("To (destination station)", to));
        row.add(UI.labeled("Journey date (click to open calendar)", date));
        form.add(row, BorderLayout.CENTER);

        JPanel buttons = UI.panel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        JButton search = UI.button("Search Trains", UI.PRIMARY);
        JButton back = UI.button("Back to Dashboard", UI.SECONDARY);
        search.addActionListener(e -> search(
                StationPicker.value(from), StationPicker.value(to), date.getText()));
        back.addActionListener(e -> AppWindow.showHome());
        buttons.add(search);
        buttons.add(back);
        form.add(buttons, BorderLayout.SOUTH);
        UI.put(this, UI.fixHeight(form), 4);

        // Popular routes: click one to fill both dropdowns
        UI.Card popular = new UI.Card(new BorderLayout(0, 14), 26);
        popular.add(UI.label("Popular routes", Theme.HEADING, Theme.WALNUT), BorderLayout.NORTH);
        JPanel chips = UI.panel(new GridLayout(0, 3, 12, 12));
        for (String[] r : ROUTES) {
            JButton chip = UI.button(r[0] + "  to  " + r[1], UI.SECONDARY);
            chip.addActionListener(e -> {
                from.setSelectedItem(r[0]);
                to.setSelectedItem(r[1]);
            });
            chips.add(chip);
        }
        popular.add(chips, BorderLayout.CENTER);
        UI.put(this, UI.fixHeight(popular), 18);
    }
}