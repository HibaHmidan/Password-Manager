package gui;

import model.Element;
import model.Entity;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;

public class DetailPanel extends JPanel {

    private JTextField nameField;
    private JTextArea descriptionField;


    public DetailPanel() {
        setLayout(new BorderLayout());
    }

    public void showDetails(Element element, DefaultMutableTreeNode node, DefaultTreeModel treeModel) {
        removeAll();

        if (element == null) {
            revalidate();
            repaint();
            return;
        }

        // Panel mit BoxLayout für linksbündige Darstellung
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

        // Nur bei ENTER übernehmen
        nameField.addActionListener(e -> {
            element.setName(nameField.getText());
            treeModel.nodeChanged(node); // aktualisiere Baum
        });

        mainPanel.add(nameField);
        mainPanel.add(Box.createVerticalStrut(10));

        // --- Passwort ---
        if(element instanceof Entity) {
            JLabel passwordLabel = new JLabel("Password:");
            passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(passwordLabel);
            mainPanel.add(Box.createVerticalStrut(5));

            JPasswordField passwordField = new JPasswordField(20);
            passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
            passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
            passwordField.setText(((Entity) element).getPassword());
            //setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            // Nur bei ENTER übernehmen
            /*passwordField.addActionListener(e -> {
                ((Entity) element).setPassword(new String(passwordField.getPassword()));
            });*/
            passwordField.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    ((Entity) element).setPassword(new String(passwordField.getPassword()));
                }
            });
            /*InputMap ip = passwordField.getInputMap(JComponent.WHEN_FOCUSED);
            ActionMap ap = passwordField.getActionMap();
            ip.put(KeyStroke.getKeyStroke("ENTER"), "savePassword");
            ap.put("savePassword", new AbstractAction(){
                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            ((Entity) element).setPassword(passwordField.getText());
                        }
            });*/
            mainPanel.add(Box.createVerticalStrut(5));
            mainPanel.add(passwordField);
        }

        // --- Description (nur für Entities) ---
        if (element instanceof Entity) {
            JLabel descLabel = new JLabel("Description:");
            descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            mainPanel.add(descLabel);
            mainPanel.add(Box.createVerticalStrut(5));

            descriptionField = new JTextArea(((Entity) element).getInformation(), 5, 20);
            descriptionField.setLineWrap(true);
            descriptionField.setWrapStyleWord(true);

            // Nur bei ENTER speichern → KeyBinding
            descriptionField.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    ((Entity) element).setInformation(descriptionField.getText());
                }
            });
            /*
            InputMap im = descriptionField.getInputMap(JComponent.WHEN_FOCUSED);
            ActionMap am = descriptionField.getActionMap();

            im.put(KeyStroke.getKeyStroke("ENTER"), "saveDescription");
            am.put("saveDescription", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    ((Entity) element).setInformation(descriptionField.getText());
                    // füge optional eine kleine Bestätigung hinzu
                    JOptionPane.showMessageDialog(DetailPanel.this, "Description saved.");
                }
            });*/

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
