package utils;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

public class Theme {

    public static boolean dark = false;

    // These change when the theme is toggled
    public static Color BACKGROUND, BACKGROUND_2, CARD, WALNUT, SAGE,
            DARK_GREEN, LIGHT_PINK, TEXT, BORDER, MUTED;

    // These never change
    public static final Color ON_SAGE = new Color(35, 48, 38);
    public static final Color IVORY = new Color(250, 248, 242);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 28);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 20);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);

    static {
        apply();
    }

    public static void toggle() {
        dark = !dark;
        apply();
    }

    private static void apply() {
        if (!dark) {
            BACKGROUND = new Color(243, 239, 230);
            BACKGROUND_2 = new Color(226, 232, 212);
            CARD = new Color(250, 248, 242);
            WALNUT = new Color(90, 62, 43);
            SAGE = new Color(135, 169, 107);
            DARK_GREEN = new Color(52, 70, 56);
            LIGHT_PINK = new Color(250, 215, 215);
            TEXT = new Color(69, 65, 59);
            BORDER = new Color(216, 208, 194);
            MUTED = new Color(125, 116, 103);
        } else {
            BACKGROUND = new Color(31, 29, 26);
            BACKGROUND_2 = new Color(40, 47, 38);
            CARD = new Color(46, 43, 38);
            WALNUT = new Color(229, 203, 172);
            SAGE = new Color(135, 169, 107);
            DARK_GREEN = new Color(74, 112, 82);
            LIGHT_PINK = new Color(122, 74, 78);
            TEXT = new Color(233, 227, 215);
            BORDER = new Color(78, 72, 63);
            MUTED = new Color(168, 160, 146);
        }
        // Makes pop-up dialogs follow the theme too
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
    }
}