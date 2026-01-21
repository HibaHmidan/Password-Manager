package gui;

import model.Element;
import model.Entity;
import model.ElementEvent;
import model.EventDispatcher;
import utils.PasswordManagerUtils;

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

        // Also update name when focus lost
        nameField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                element.setName(nameField.getText());
            }
        });

        mainPanel.add(nameField);
        mainPanel.add(Box.createVerticalStrut(10));

        // --- Password ---
        if (element instanceof Entity entity) {
            JLabel passwordLabel = new JLabel("Password:");
            passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(passwordLabel);
            mainPanel.add(Box.createVerticalStrut(5));

            JPasswordField passwordField = new JPasswordField(20);
            passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
            passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
            passwordField.setText(entity.getPassword() == null ? "" : entity.getPassword());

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
                    entity.setPassword(new String(passwordField.getPassword()));
                }
            });

            // --- Generator controls (parameterization) ---
            JPanel generatorPanel = new JPanel();
            generatorPanel.setLayout(new BoxLayout(generatorPanel, BoxLayout.Y_AXIS));
            generatorPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            // Row 1: length
            JPanel lengthRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            JLabel lengthLabel = new JLabel("Length:");
            JSpinner lengthSpinner = new JSpinner(new SpinnerNumberModel(16, 1, 256, 1));
            ((JSpinner.DefaultEditor) lengthSpinner.getEditor()).getTextField().setColumns(4);
            lengthRow.add(lengthLabel);
            lengthRow.add(lengthSpinner);

            // Row 2: checkboxes
            JPanel typeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            JCheckBox lettersBox = new JCheckBox("Letters", true);
            JCheckBox digitsBox = new JCheckBox("Digits", true);
            JCheckBox specialBox = new JCheckBox("Special", true);
            typeRow.add(lettersBox);
            typeRow.add(digitsBox);
            typeRow.add(specialBox);

            // Row 3: generate button
            JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            JButton generateButton = new JButton("Generate");
            buttonRow.add(generateButton);

            // Disable generate when no category selected (better UX)
            Runnable updateGenerateEnabled = () -> {
                boolean any = lettersBox.isSelected() || digitsBox.isSelected() || specialBox.isSelected();
                generateButton.setEnabled(any);
            };
            lettersBox.addActionListener(e -> updateGenerateEnabled.run());
            digitsBox.addActionListener(e -> updateGenerateEnabled.run());
            specialBox.addActionListener(e -> updateGenerateEnabled.run());
            updateGenerateEnabled.run();

            generateButton.addActionListener(e -> {
                try {
                    int len = (Integer) lengthSpinner.getValue();
                    boolean incLetters = lettersBox.isSelected();
                    boolean incDigits = digitsBox.isSelected();
                    boolean incSpecial = specialBox.isSelected();

                    String generated = PasswordManagerUtils.generatePassword(len, incLetters, incDigits, incSpecial);

                    passwordField.setText(generated);
                    entity.setPassword(generated); // save immediately

                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            ex.getMessage(),
                            "Invalid parameters",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            });

            generatorPanel.add(lengthRow);
            generatorPanel.add(Box.createVerticalStrut(5));
            generatorPanel.add(typeRow);
            generatorPanel.add(Box.createVerticalStrut(5));
            generatorPanel.add(buttonRow);

            // Add to main panel
            mainPanel.add(passwordField);
            mainPanel.add(Box.createVerticalStrut(5));
            mainPanel.add(showPasswordCheckBox);
            mainPanel.add(Box.createVerticalStrut(8));
            mainPanel.add(generatorPanel);
            mainPanel.add(Box.createVerticalStrut(10));
        }

        // --- Description (Entities only) ---
        if (element instanceof Entity entity) {
            JLabel descLabel = new JLabel("Description:");
            descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(descLabel);
            mainPanel.add(Box.createVerticalStrut(5));

            descriptionField = new JTextArea(entity.getInformation(), 5, 20);
            descriptionField.setLineWrap(true);
            descriptionField.setWrapStyleWord(true);

            // Save description when leaving the field
            descriptionField.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    entity.setInformation(descriptionField.getText());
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
