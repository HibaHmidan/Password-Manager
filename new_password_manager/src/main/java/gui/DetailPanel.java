package gui;

import model.Element;
import model.Entity;
import model.ElementEvent;
import model.EventDispatcher;

import javax.swing.*;
import java.awt.*;

public class DetailPanel extends JPanel implements ElementEventListener {

    private JTextField nameField;
    private JTextArea descriptionField;

    public DetailPanel() {
        setLayout(new BorderLayout());
    }

    @Override
    public void addNotify() {
        super.addNotify();
        EventDispatcher.getInstance().addListener(this);
    }

    @Override
    public void removeNotify() {
        EventDispatcher.getInstance().removeListener(this);
        super.removeNotify();
    }

    @Override
    public void addListener(ElementEventListener listener) {
        EventDispatcher.getInstance().addListener(listener);
    }

    @Override
    public void removeListener(ElementEventListener listener) {
        EventDispatcher.getInstance().removeListener(listener);
    }

    @Override
    public void elementChanged(final ElementEvent event) {
        SwingUtilities.invokeLater(() -> handleElementEvent(event));
    }

    public void handleElementEvent(ElementEvent event) {
        if (event == null) {
            showDetails((Element) null);
            return;
        }
        Element element = null;
        try {
            element = event.getSource();
        } catch (Throwable ignored) {}
        showDetails(element);
    }

    public void showDetails(Element element) {
        removeAll();

        if (element == null) {
            revalidate();
            repaint();
            return;
        }

        // Panel with BoxLayout for left-aligned layout
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // --- Name ---
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(nameLabel);
        mainPanel.add(Box.createVerticalStrut(5));

        nameField = new JTextField(element.getName());
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Update name on ENTER
        nameField.addActionListener(e -> element.setName(nameField.getText()));

        // ✅ ALSO update name when user clicks away (focus lost)
        nameField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                element.setName(nameField.getText());
            }
        });

        mainPanel.add(nameField);
        mainPanel.add(Box.createVerticalStrut(10));

        // --- Password ---
        if (element instanceof Entity) {
            JLabel passwordLabel = new JLabel("Password:");
            passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(passwordLabel);
            mainPanel.add(Box.createVerticalStrut(5));

            JPasswordField passwordField = new JPasswordField(20);
            passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
            passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
            passwordField.setText(((Entity) element).getPassword());

            JCheckBox showPasswordCheckBox = new JCheckBox("Show password");
            showPasswordCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
            showPasswordCheckBox.addActionListener(e -> {
                if (showPasswordCheckBox.isSelected()) {
                    passwordField.setEchoChar((char) 0);
                } else {
                    passwordField.setEchoChar('\u2022');
                }
            });

            // Save password when leaving the field
            passwordField.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    ((Entity) element).setPassword(new String(passwordField.getPassword()));
                }
            });

            mainPanel.add(Box.createVerticalStrut(5));
            mainPanel.add(passwordField);
            mainPanel.add(showPasswordCheckBox);
            mainPanel.add(Box.createVerticalStrut(10));
        }

        // --- Description (Entities only) ---
        if (element instanceof Entity) {
            JLabel descLabel = new JLabel("Description:");
            descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(descLabel);
            mainPanel.add(Box.createVerticalStrut(5));

            descriptionField = new JTextArea(((Entity) element).getInformation(), 5, 20);
            descriptionField.setLineWrap(true);
            descriptionField.setWrapStyleWord(true);

            // Save description when leaving the field
            descriptionField.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    ((Entity) element).setInformation(descriptionField.getText());
                }
            });

            JScrollPane scrollPane = new JScrollPane(descriptionField);
            scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
            scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            mainPanel.add(scrollPane);
        }

        add(mainPanel, BorderLayout.NORTH);
        revalidate();
        repaint();
    }
}
