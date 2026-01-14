package gui;

import model.*;
import io.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.tree.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CategoryTreePanel extends JPanel implements ElementEventListener {

    private JTree tree;
    private DefaultTreeModel treeModel;

    // Keep an unfiltered “full” model reference so we can restore it after search
    private DefaultTreeModel fullTreeModel;

    private Category rootCategory;
    private TreeSelectionListener selectionListener;
    private File lastDirectory;

    // Search UI
    private JTextField searchField;

    public CategoryTreePanel() {
        setLayout(new BorderLayout());

        rootCategory = new Category();
        rootCategory.setName("Root");

        DefaultMutableTreeNode rootNode = buildTreeNode(rootCategory);
        treeModel = new DefaultTreeModel(rootNode);
        fullTreeModel = treeModel;

        tree = new JTree(treeModel);
        tree.setRootVisible(true);
        tree.setShowsRootHandles(true);
        tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);

        // Keep detail-panel selection working even when model is filtered
        tree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
            if (selectedNode != null && selectionListener != null) {
                Object obj = selectedNode.getUserObject();
                if (obj instanceof Element) {
                    selectionListener.elementSelected(
                            (Element) obj,
                            selectedNode,
                            (DefaultTreeModel) tree.getModel()
                    );
                }
            }
        });

        initTreeRenderer();

        // Search bar at the top
        add(buildSearchPanel(), BorderLayout.NORTH);

        initContextMenu();

        add(new JScrollPane(tree), BorderLayout.CENTER);
    }

    public void setSelectionListener(TreeSelectionListener listener) {
        this.selectionListener = listener;
    }

    private void initTreeRenderer() {
        tree.setCellRenderer(new DefaultTreeCellRenderer() {
            private final Icon folderIcon = UIManager.getIcon("FileView.directoryIcon");
            private final Icon fileIcon = UIManager.getIcon("FileView.fileIcon");

            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                          boolean selected, boolean expanded,
                                                          boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
                Object obj = node.getUserObject();
                if (obj instanceof Category) setIcon(folderIcon);
                else if (obj instanceof Entity) setIcon(fileIcon);
                return this;
            }
        });
    }

    // -----------------------------
    // Search UI + filter behaviour
    // -----------------------------

    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JLabel label = new JLabel("Search:");
        searchField = new JTextField();

        panel.add(label, BorderLayout.WEST);
        panel.add(searchField, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applySearch(); }
            @Override public void removeUpdate(DocumentEvent e) { applySearch(); }
            @Override public void changedUpdate(DocumentEvent e) { applySearch(); }
        });

        return panel;
    }

    private void applySearch() {
        String query = searchField.getText();
        if (query == null) query = "";
        query = query.trim().toLowerCase();

        // --- No search text: restore full tree exactly as before ---
        if (query.isEmpty()) {
            tree.setModel(fullTreeModel);
            treeModel = fullTreeModel;

            tree.setRootVisible(true);
            tree.setShowsRootHandles(true);

            expandAll();
            return;
        }

        // Collect matching entities (search exclusively on entry name)
        List<Entity> matches = new ArrayList<>();
        collectMatchingEntities(rootCategory, query, matches);

        // --- No matches: show completely empty view (no Root visible) ---
        if (matches.isEmpty()) {
            DefaultMutableTreeNode emptyRoot = new DefaultMutableTreeNode(); // no label
            DefaultTreeModel emptyModel = new DefaultTreeModel(emptyRoot);

            tree.setModel(emptyModel);
            treeModel = emptyModel;

            tree.setRootVisible(false);
            tree.setShowsRootHandles(false);
            return;
        }

        // --- Matches found: show only matching entries (no Root visible) ---
        DefaultMutableTreeNode filteredRoot = new DefaultMutableTreeNode(); // unlabeled root
        for (Entity e : matches) {
            filteredRoot.add(new DefaultMutableTreeNode(e));
        }

        DefaultTreeModel filteredModel = new DefaultTreeModel(filteredRoot);
        tree.setModel(filteredModel);
        treeModel = filteredModel;

        tree.setRootVisible(false);
        tree.setShowsRootHandles(false);

        expandAll();
    }


    private void collectMatchingEntities(Category category, String query, List<Entity> matches) {
        for (Element child : category.getChildren()) {
            if (child instanceof Entity) {
                String name = child.getName() == null ? "" : child.getName().toLowerCase();
                if (name.contains(query)) {
                    matches.add((Entity) child);
                }
            } else if (child instanceof Category) {
                collectMatchingEntities((Category) child, query, matches);
            }
        }
    }

    private void expandAll() {
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
    }

    // -----------------------------
    // Context Menu (right-click)
    // -----------------------------

    private void initContextMenu() {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem newCategoryItem = new JMenuItem("New Category");
        newCategoryItem.addActionListener(e -> addCategory());
        menu.add(newCategoryItem);

        JMenuItem newEntityItem = new JMenuItem("New Entry");
        newEntityItem.addActionListener(e -> addEntity());
        menu.add(newEntityItem);

        menu.addSeparator();

        JMenuItem deleteItem = new JMenuItem("Delete");
        deleteItem.addActionListener(e -> deleteSelected());
        menu.add(deleteItem);

        // IMPORTANT: right click should select the node under the mouse
        tree.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) { maybeShowPopup(e); }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) { maybeShowPopup(e); }

            private void maybeShowPopup(java.awt.event.MouseEvent e) {
                if (e.isPopupTrigger()) {
                    TreePath path = tree.getPathForLocation(e.getX(), e.getY());
                    if (path != null) {
                        tree.setSelectionPath(path);
                        menu.show(tree, e.getX(), e.getY());
                    }
                }
            }
        });
    }

    // -----------------------------
    // CRUD operations
    // (clear search before edits)
    // -----------------------------

    private void clearSearchIfActive() {
        if (searchField != null && !searchField.getText().trim().isEmpty()) {
            searchField.setText(""); // triggers applySearch() and restores full tree
        }
    }

    private void deleteSelected() {
        clearSearchIfActive();

        DefaultMutableTreeNode node = getSelectedNode();
        if (node == null || node == fullTreeModel.getRoot()) return;

        Element element = (Element) node.getUserObject();
        if (element instanceof Category && !((Category) element).getChildren().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category is not empty!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete selected element?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) node.getParent();
        ((Category) parentNode.getUserObject()).removeChild(element);

        fullTreeModel.removeNodeFromParent(node);
        tree.setSelectionPath(new TreePath(parentNode.getPath()));
    }

    // --- Add Category ---
    public void addCategory() {
        clearSearchIfActive();

        DefaultMutableTreeNode selectedNode = getSelectedNode();
        if (selectedNode == null) selectedNode = (DefaultMutableTreeNode) fullTreeModel.getRoot();

        Element selectedElement = (Element) selectedNode.getUserObject();

        DefaultMutableTreeNode parentNode = selectedNode;
        Element parentElement = selectedElement;

        if (!(selectedElement instanceof Category)) {
            parentNode = (DefaultMutableTreeNode) selectedNode.getParent();
            if (parentNode == null) return;
            parentElement = (Element) parentNode.getUserObject();
        }

        if (!(parentElement instanceof Category)) return;

        Category newCat = new Category();
        newCat.setName("New Category");
        ((Category) parentElement).addChild(newCat);

        DefaultMutableTreeNode newNode = buildTreeNode(newCat);
        fullTreeModel.insertNodeInto(newNode, parentNode, parentNode.getChildCount());
        TreePath newPath = new TreePath(newNode.getPath());
        tree.scrollPathToVisible(newPath);
        tree.setSelectionPath(newPath);
    }

    // --- Add Entity ---
    public void addEntity() {
        clearSearchIfActive();

        DefaultMutableTreeNode selectedNode = getSelectedNode();
        if (selectedNode == null) selectedNode = (DefaultMutableTreeNode) fullTreeModel.getRoot();

        Element selectedElement = (Element) selectedNode.getUserObject();

        DefaultMutableTreeNode parentNode = selectedNode;
        Element parentElement = selectedElement;

        if (!(selectedElement instanceof Category)) {
            parentNode = (DefaultMutableTreeNode) selectedNode.getParent();
            if (parentNode == null) return;
            parentElement = (Element) parentNode.getUserObject();
        }

        if (!(parentElement instanceof Category)) return;

        Entity newEntity = new Entity();
        newEntity.setName("New Entity");
        ((Category) parentElement).addChild(newEntity);

        DefaultMutableTreeNode newNode = buildTreeNode(newEntity);
        fullTreeModel.insertNodeInto(newNode, parentNode, parentNode.getChildCount());
        TreePath newPath = new TreePath(newNode.getPath());
        tree.scrollPathToVisible(newPath);
        tree.setSelectionPath(newPath);
    }

    // --- Save Category ---
    public void saveCategory() {
        clearSearchIfActive();

        DefaultMutableTreeNode selectedNode = getSelectedNode();
        if (selectedNode == null) return;
        Element element = (Element) selectedNode.getUserObject();
        if (!(element instanceof Category)) return;

        JFileChooser chooser = new JFileChooser(lastDirectory);
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;
        lastDirectory = chooser.getCurrentDirectory();

        File file = chooser.getSelectedFile();

        try {
            CategoryIO io = new CategoryIO();
            String masterPassword = MainFrame.getMasterPassword();
            io.saveCategory(file, (Category) element, masterPassword);
            JOptionPane.showMessageDialog(this, "Category saved successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + ex.getMessage());
        }
    }

    // --- Load Category ---
    public void loadCategory() {
        clearSearchIfActive();

        JFileChooser chooser = new JFileChooser(lastDirectory);
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;
        lastDirectory = chooser.getCurrentDirectory();

        File file = chooser.getSelectedFile();

        try {
            CategoryIO io = new CategoryIO();
            String masterPassword = MainFrame.getMasterPassword();
            Category loaded = io.loadCategory(file, masterPassword);
            rootCategory.addChild(loaded);

            DefaultMutableTreeNode rootNode = (DefaultMutableTreeNode) fullTreeModel.getRoot();
            DefaultMutableTreeNode newNode = buildTreeNode(loaded);
            fullTreeModel.insertNodeInto(newNode, rootNode, rootNode.getChildCount());
            tree.scrollPathToVisible(new TreePath(newNode.getPath()));

            JOptionPane.showMessageDialog(this, "Category loaded successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load: " + ex.getMessage());
        }
    }

    // -----------------------------
    // Tree helpers
    // -----------------------------

    private DefaultMutableTreeNode getSelectedNode() {
        TreePath path = tree.getSelectionPath();
        return path == null ? null : (DefaultMutableTreeNode) path.getLastPathComponent();
    }

    private DefaultMutableTreeNode buildTreeNode(Element element) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(element);
        if (element instanceof Category) {
            for (Element child : ((Category) element).getChildren()) {
                node.add(buildTreeNode(child));
            }
        }
        return node;
    }

    // -----------------------------
    // Event handling
    // -----------------------------

    @Override
    public void addListener(final ElementEventListener listener) {
        EventDispatcher.getInstance().addListener(listener);
    }

    @Override
    public void removeListener(final ElementEventListener listener) {
        EventDispatcher.getInstance().removeListener(listener);
    }

    @Override
    public void elementChanged(final ElementEvent event) {
        if (event == null) return;

        SwingUtilities.invokeLater(() -> {
            try {
                // If user is searching, simplest correct behavior:
                // re-apply filter so the view stays consistent with name changes
                if (searchField != null && !searchField.getText().trim().isEmpty()) {
                    applySearch();
                    return;
                }

                DefaultTreeModel activeModel = (DefaultTreeModel) tree.getModel();

                Element element = null;
                try {
                    Object src = event.getSource();
                    if (src instanceof Element) {
                        element = event.getSource();
                    }
                } catch (Throwable ignored) {}

                if (element != null) {
                    DefaultMutableTreeNode found = findNode(activeModel, element);
                    if (found != null) {
                        activeModel.nodeChanged(found);
                        TreePath path = new TreePath(found.getPath());
                        tree.setSelectionPath(path);
                        tree.scrollPathToVisible(path);
                    }
                } else {
                    activeModel.reload();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private DefaultMutableTreeNode findNode(DefaultTreeModel model, final Element element) {
        if (element == null || model == null) return null;
        Object rootObj = model.getRoot();
        if (!(rootObj instanceof DefaultMutableTreeNode)) return null;
        return findNodeRecursive((DefaultMutableTreeNode) rootObj, element);
    }

    private DefaultMutableTreeNode findNodeRecursive(final DefaultMutableTreeNode node, final Element target) {
        if (node == null) return null;
        Object user = node.getUserObject();
        if (user instanceof Element && user.equals(target)) {
            return node;
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            DefaultMutableTreeNode child = (DefaultMutableTreeNode) node.getChildAt(i);
            DefaultMutableTreeNode found = findNodeRecursive(child, target);
            if (found != null) return found;
        }
        return null;
    }
}
