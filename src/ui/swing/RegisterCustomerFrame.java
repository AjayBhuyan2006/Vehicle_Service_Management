// File: ui/swing/RegisterCustomerFrame.java
package ui.swing;

import javax.swing.*;
import java.awt.*;

/**
 * RegisterCustomerFrame — Registration form embedded in the card deck.
 * "Back to Login" button navigates back to CARD_MAIN (same as console's
 * typing "Back" after registering).
 */
public class RegisterCustomerFrame extends JPanel {

    private final LoginFrame app;

    private JTextField     nameField;
    private JTextField     mobileField;
    private JTextField     emailField;
    private JPasswordField passwordField;
    private JTextField     addressField;

    public RegisterCustomerFrame(LoginFrame app) {
        this.app = app;
        buildUI();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());
        setBackground(new Color(28, 40, 60));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        // Title
        JLabel title = new JLabel("New Customer Registration", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        card.add(title, g);

        g.gridy = 1; card.add(new JSeparator(), g);
        g.gridwidth = 1;

        // Form fields
        nameField     = addRow(card, g, "Full Name:",  2);
        mobileField   = addRow(card, g, "Mobile:",     3);
        emailField    = addRow(card, g, "Email:",      4);

        g.gridx = 0; g.gridy = 5; card.add(new JLabel("Password:"), g);
        passwordField = new JPasswordField();
        g.gridx = 1; card.add(passwordField, g);

        addressField  = addRow(card, g, "Address:",   6);

        // Register button
        JButton regBtn = new JButton("Register");
        LoginFrame.styleBtn(regBtn, new Color(34, 139, 34), Color.WHITE);
        regBtn.setFont(new Font("Arial", Font.BOLD, 13));
        g.gridx = 0; g.gridy = 7; g.gridwidth = 2;
        card.add(regBtn, g);

        // Back to login
        JButton backBtn = new JButton("← Back to Login");
        LoginFrame.styleBtn(backBtn, new Color(100, 100, 100), Color.WHITE);
        g.gridy = 8;
        card.add(backBtn, g);

        add(card);

        // ── Actions ──────────────────────────────────────────────────
        regBtn.addActionListener(e -> {
            String name     = nameField.getText().trim();
            String mobile   = mobileField.getText().trim();
            String email    = emailField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String address  = addressField.getText().trim();

            if (name.isEmpty() || mobile.isEmpty() || email.isEmpty() || password.isEmpty()) {
                app.warn("Name, Mobile, Email, and Password are required.");
                return;
            }
            try {
                app.customerService.register(name, mobile, email, password, address);
                app.success("Registration successful! You can now login.");
                clearFields();
                app.switchTo(LoginFrame.CARD_MAIN);
            } catch (Exception ex) {
                app.error(ex.getMessage());
            }
        });

        backBtn.addActionListener(e -> {
            clearFields();
            app.switchTo(LoginFrame.CARD_MAIN);
        });
    }

    private JTextField addRow(JPanel panel, GridBagConstraints g, String label, int row) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1;
        panel.add(new JLabel(label), g);
        JTextField field = new JTextField();
        g.gridx = 1; panel.add(field, g);
        return field;
    }

    private void clearFields() {
        nameField.setText("");
        mobileField.setText("");
        emailField.setText("");
        passwordField.setText("");
        addressField.setText("");
    }
}