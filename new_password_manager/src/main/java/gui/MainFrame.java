
package gui;

import javax.swing.*;
import java.awt.*;

// Hauptfenster der Applikation
public class MainFrame extends JFrame {
    private static String masterPassword;

    public static String getMasterPassword() {
        return masterPassword;
    }

    public MainFrame() {
        setTitle("Password Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        CategoryTreePanel treePanel = new CategoryTreePanel();
        DetailPanel detailPanel = new DetailPanel();
        MenuBarPanel menuBarPanel = new MenuBarPanel(treePanel);

        setJMenuBar(menuBarPanel.getMenuBar());

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(treePanel), new JScrollPane(detailPanel));
        splitPane.setDividerLocation(300);
        add(splitPane, BorderLayout.CENTER);

        // Verbindung Baum → DetailPanel
        treePanel.setSelectionListener((element, node, model) -> {
            detailPanel.showDetails(element);
        });
    }

    public static void main(String[] args) {
        masterPassword = LoginDialog.showLoginDialog();
        if (masterPassword == null || masterPassword.isEmpty()) {
            System.exit(0);
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
