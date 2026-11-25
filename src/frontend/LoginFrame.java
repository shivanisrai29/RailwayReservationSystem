
package frontend;

import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    public LoginFrame() {

        setTitle("Railway Reservation System");

        setSize(900, 550);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new GridLayout(1, 2));

        // LEFT PANEL - BRANDING

        JPanel leftPanel = new JPanel();

        leftPanel.setBackground(Theme.WALNUT);

        leftPanel.setLayout(new GridBagLayout());

        JLabel title = new JLabel(
                "<html>RAILWAY<br>RESERVATION<br>SYSTEM</html>"
        );

        title.setFont(new Font("Serif", Font.BOLD, 30));

        title.setForeground(Theme.CARD);

        leftPanel.add(title);

        // RIGHT PANEL - LOGIN FORM

        JPanel rightPanel = new JPanel();

        rightPanel.setBackground(Theme.BACKGROUND);

        rightPanel.setLayout(new GridBagLayout());

        JPanel form = new JPanel();

        form.setBackground(Theme.BACKGROUND);

        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Welcome Back");

        heading.setFont(new Font("SansSerif", Font.BOLD, 28));

        heading.setForeground(Theme.WALNUT);

        JLabel subtitle = new JLabel(
                "Login to continue your journey"
        );

        subtitle.setForeground(Theme.TEXT);

        JLabel usernameLabel = new JLabel("Username");

        JTextField usernameField = new JTextField(20);

        usernameField.setMaximumSize(
                new Dimension(280, 38)
        );

        JLabel passwordLabel = new JLabel("Password");

        JPasswordField passwordField =
                new JPasswordField(20);

        passwordField.setMaximumSize(
                new Dimension(280, 38)
        );

        JButton loginButton = new JButton("LOGIN");

        loginButton.setBackground(Theme.SAGE);

        loginButton.setForeground(Color.WHITE);

        loginButton.setFocusPainted(false);

        loginButton.setMaximumSize(
                new Dimension(280, 42)
        );

        loginButton.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        this,
                        "Login screen is ready! Authentication will be connected next."
                )
        );
        JButton registerButton =
                new JButton("Create New Account");
        registerButton.addActionListener(e -> {
            new RegisterFrame();
        });
        registerButton.setForeground(Theme.WALNUT);

        registerButton.setBackground(Theme.BACKGROUND);

        registerButton.setBorderPainted(false);

        // ADD COMPONENTS

        form.add(heading);

        form.add(Box.createVerticalStrut(10));

        form.add(subtitle);

        form.add(Box.createVerticalStrut(35));

        form.add(usernameLabel);

        form.add(Box.createVerticalStrut(5));

        form.add(usernameField);

        form.add(Box.createVerticalStrut(20));

        form.add(passwordLabel);

        form.add(Box.createVerticalStrut(5));

        form.add(passwordField);

        form.add(Box.createVerticalStrut(30));

        form.add(loginButton);

        form.add(Box.createVerticalStrut(15));

        form.add(registerButton);

        rightPanel.add(form);

        // ADD BOTH PANELS TO FRAME

        add(leftPanel);

        add(rightPanel);

        setVisible(true);
    }
}

