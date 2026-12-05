package frontend;

import utils.Session;
import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    private final JTextField userField = UI.field();
    private final JPasswordField passField = UI.password();

    public LoginPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());   // keeps the card centred

        userField.setColumns(26);
        passField.setColumns(26);

        UI.Card card = new UI.Card(null, 38);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        UI.put(card, UI.label("Welcome back", Theme.TITLE, Theme.WALNUT), 0);
        UI.put(card, UI.label("Sign in to book and manage your train journeys.", Theme.BODY, Theme.MUTED), 6);
        UI.put(card, UI.labeled("Username", userField), 26);
        UI.put(card, UI.labeled("Password", passField), 14);

        JButton login = UI.fixHeight(UI.button("Login", UI.PRIMARY));
        login.addActionListener(e -> doLogin());
        UI.put(card, login, 24);

        JButton create = UI.fixHeight(UI.button("Create New Account", UI.SECONDARY));
        create.addActionListener(e -> AppWindow.showRegister());
        UI.put(card, create, 10);

        UI.put(card, UI.label("Demo account:  demo  /  demo123", Theme.SMALL, Theme.MUTED), 16);
        add(card);

        // Makes the Enter key press the Login button
        SwingUtilities.invokeLater(() -> AppWindow.getFrame().getRootPane().setDefaultButton(login));
    }

    private void doLogin() {
    String user = userField.getText().trim().toLowerCase();
    String pass = new String(passField.getPassword());

    if (user.isEmpty() || pass.isEmpty()) {
        UI.warn("Please enter your username and password.");
        return;
    }

    try {
        backend.UserService service = new backend.UserService();

        System.out.println("LOGIN BUTTON CONNECTED TO USERSERVICE");

        boolean valid = service.loginUser(user, pass);

        if (valid) {
            UI.info("Login successful!");
            AppWindow.showHome();
        } else {
            UI.warn("Incorrect username or password.");
        }

    } catch (java.sql.SQLException ex) {
        ex.printStackTrace();
        UI.warn("Database connection failed.");
    }
}
}