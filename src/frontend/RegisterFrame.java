
package frontend;

import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    public RegisterFrame() {

        setTitle("Create Account - Railway Reservation");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // LEFT BRANDING PANEL
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Theme.WALNUT);

        JLabel title = new JLabel(
                "<html>YOUR JOURNEY<br>BEGINS HERE</html>"
        );

        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(Theme.CARD);

        leftPanel.add(title);

        // RIGHT REGISTRATION PANEL
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Theme.BACKGROUND);
        rightPanel.setLayout(new GridBagLayout());

        JPanel form = new JPanel();
        form.setBackground(Theme.BACKGROUND);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Create Account");
        heading.setFont(new Font("SansSerif", Font.BOLD, 28));
        heading.setForeground(Theme.WALNUT);

        JLabel nameLabel = new JLabel("Full Name");
        JTextField nameField = new JTextField(20);

        JLabel emailLabel = new JLabel("Email");
        JTextField emailField = new JTextField(20);

        JLabel usernameLabel = new JLabel("Username");
        JTextField usernameField = new JTextField(20);

        JLabel passwordLabel = new JLabel("Password");
        JPasswordField passwordField = new JPasswordField(20);

        JButton registerButton = new JButton("CREATE ACCOUNT");

        registerButton.setBackground(Theme.SAGE);
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);

        JButton backButton = new JButton("Back to Login");

        backButton.setBackground(Theme.BACKGROUND);
        backButton.setForeground(Theme.WALNUT);
        backButton.setBorderPainted(false);

        form.add(heading);
        form.add(Box.createVerticalStrut(25));

        addField(form, nameLabel, nameField);
        addField(form, emailLabel, emailField);
        addField(form, usernameLabel, usernameField);
        addField(form, passwordLabel, passwordField);

        form.add(Box.createVerticalStrut(20));
        form.add(registerButton);
        form.add(Box.createVerticalStrut(10));
        form.add(backButton);

        rightPanel.add(form);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);

        // BUTTON ACTIONS

        backButton.addActionListener(e -> dispose());

        registerButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(
                    passwordField.getPassword()
            );

            if (name.isEmpty() || email.isEmpty()
                    || username.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please fill in all fields."
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Registration UI is ready. Backend integration is next."
                );
            }
        });

        setVisible(true);
    }

    private void addField(
            JPanel panel,
            JLabel label,
            JComponent field) {

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));

        field.setMaximumSize(new Dimension(280, 35));

        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }
}
