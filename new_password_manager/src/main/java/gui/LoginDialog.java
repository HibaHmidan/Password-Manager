package gui;

import utils.PasswordManagerUtils;

import javax.swing.*;
import java.awt.*;

public class LoginDialog {

    public static String showLoginDialog() {

        // Build UI ONCE (do not rebuild inside the loop)
        JTextArea infoText = new JTextArea(
                "Enter your master password.\n" +
                        "1. At least one upper case and one lower case character.\n" +
                        "2. At least 8 characters.\n" +
                        "3. At least one number.\n" +
                        "4. At least one special character."
        );
        infoText.setEditable(false);
        infoText.setOpaque(false);
        infoText.setFocusable(false);
        infoText.setLineWrap(true);
        infoText.setWrapStyleWord(true);

        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField();
        // Give it a stable size so it won't collapse
        passwordField.setColumns(22);
        passwordField.setPreferredSize(new Dimension(260, 24));

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.insets = new Insets(0, 0, 10, 0);
        panel.add(infoText, gc);

        gc.gridy++;
        gc.gridwidth = 2;
        gc.insets = new Insets(0, 0, 5, 0);
        panel.add(passwordLabel, gc);

        gc.gridy++;
        gc.gridwidth = 2;
        gc.insets = new Insets(0, 0, 0, 0);
        panel.add(passwordField, gc);

        while (true) {
            // focus field each time dialog opens
            SwingUtilities.invokeLater(() -> {
                passwordField.requestFocusInWindow();
                passwordField.selectAll();
            });

            int result = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "Enter the master password",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            String password = new String(passwordField.getPassword());

            try {
                PasswordManagerUtils.isValidPassword(password);
                return password;
            } catch (PasswordManagerUtils.InvalidPasswordException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        ex.getMessage(),
                        "Invalid password",
                        JOptionPane.ERROR_MESSAGE
                );
                // clear for next try
                passwordField.setText("");
            }
        }
    }
}
