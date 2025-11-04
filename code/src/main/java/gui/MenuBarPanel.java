package gui;

import javax.swing.*;

public class MenuBarPanel {

    private JMenuBar menuBar;

    public MenuBarPanel(CategoryTreePanel treePanel) {
        menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem newCategory = new JMenuItem("New Category");
        // ActionListener hinzufügen
        newCategory.addActionListener(e -> treePanel.addCategory());
        fileMenu.add(newCategory);

        JMenuItem newEntity = new JMenuItem("New Entity");
        newEntity.addActionListener(e -> treePanel.addEntity());
        fileMenu.add(newEntity);

        JMenuItem save = new JMenuItem("Save");
        save.addActionListener(e -> treePanel.saveCategory());
        fileMenu.add(save);

        JMenuItem load = new JMenuItem("Load");
        load.addActionListener(e -> treePanel.loadCategory());
        fileMenu.add(load);

        menuBar.add(fileMenu);
    }

    public JMenuBar getMenuBar() {
        return menuBar;
    }
}

