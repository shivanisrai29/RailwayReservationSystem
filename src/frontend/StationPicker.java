package frontend;

import utils.Stations;

import javax.swing.*;

public class StationPicker {

    public static final String PLACEHOLDER = "Select station";

    public static JComboBox<String> create() {
        String[] items = new String[Stations.ALL.length + 1];
        items[0] = PLACEHOLDER;
        System.arraycopy(Stations.ALL, 0, items, 1, Stations.ALL.length);
        JComboBox<String> box = UI.combo(items);
        box.setMaximumRowCount(10);
        return box;
    }

    // The chosen station, or "" if nothing is chosen yet
    public static String value(JComboBox<String> box) {
        return box.getSelectedIndex() <= 0 ? "" : (String) box.getSelectedItem();
    }
}