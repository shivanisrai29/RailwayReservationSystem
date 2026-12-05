package frontend;

//import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class RegisterPanel extends JPanel {

    private final JTextField nameField = UI.field();
    private final JTextField emailField = UI.field();
    private final JTextField userField = UI.field();
    private final JPasswordField passField = UI.password();
    private final JPasswordField confirmField = UI.password();

    public RegisterPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());

        for (JTextField f : new JTextField[]{nameField, emailField, userField, passField, confirmField}) {
            f.setColumns(18);
        }

        UI.Card card = new UI.Card(null, 38);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        UI.put(card, UI.label("Create your account", Theme.TITLE, Theme.WALNUT), 0);
        UI.put(card, UI.label("It only takes a minute. You can book tickets right after.", Theme.BODY, Theme.MUTED), 6);

        JPanel grid = UI.panel(new GridLayout(0, 2, 16, 14));
        grid.add(UI.labeled("Full name", nameField));
        grid.add(UI.labeled("Email address", emailField));
        grid.add(UI.labeled("Username", userField));
        grid.add(UI.labeled("Password (min 6 characters)", passField));
        grid.add(UI.labeled("Confirm password", confirmField));
        UI.put(card, UI.fixHeight(grid), 24);

        JPanel buttons = UI.panel(new GridLayout(1, 2, 12, 0));
        JButton create = UI.button("Create Account", UI.PRIMARY);
        JButton back = UI.button("Back to Login", UI.SECONDARY);
        create.addActionListener(e -> doRegister());
        back.addActionListener(e -> AppWindow.showLogin());
        buttons.add(create);
        buttons.add(back);
        UI.put(card, UI.fixHeight(buttons), 26);
        add(card);

        SwingUtilities.invokeLater(() -> AppWindow.getFrame().getRootPane().setDefaultButton(create));
    }

    private void doRegister() {
    String name = nameField.getText().trim();
    String email = emailField.getText().trim();
    String user = userField.getText().trim().toLowerCase();
    String pass = new String(passField.getPassword());
    String confirm = new String(confirmField.getPassword());

    if (name.isEmpty() || email.isEmpty() || user.isEmpty()
            || pass.isEmpty() || confirm.isEmpty()) {
        UI.warn("Please fill in every field.");
        return;
    }

    if (!email.matches("[A-Za-z0-9_.+-]+@[A-Za-z0-9-]+([.][A-Za-z0-9-]+)+")) {
        UI.warn("Please enter a valid email address.");
        return;
    }

    if (!user.matches("[a-z0-9_]{4,}")) {
        UI.warn("Username needs at least 4 characters.");
        return;
    }

    if (pass.length() < 6) {
        UI.warn("Password must be at least 6 characters.");
        return;
    }

    if (!pass.equals(confirm)) {
        UI.warn("The two passwords do not match.");
        return;
    }

    try {
        backend.UserService service = new backend.UserService();

        boolean registered = service.registerUser(
                UI.titleCase(name), email, user, pass
        );

        if (registered) {
            UI.info("Account created! Please log in.");
            AppWindow.showLogin();
        }

    } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
        UI.warn("Username or email is already registered.");

    } catch (java.sql.SQLException ex) {
        ex.printStackTrace();
        UI.warn("Registration failed. Please check database connection.");
    }
}
}