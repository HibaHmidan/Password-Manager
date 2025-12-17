
package gui;

import model.*;
import io.*;

import javax.swing.*;
import javax.swing.tree.*;
import java.awt.*;
import java.io.File;

public class CategoryTreePanel extends JPanel implements ElementEventListener {

    private JTree tree;
    private DefaultTreeModel treeModel;
    private Category rootCategory;
    private TreeSelectionListener selectionListener;
    private File lastDirectory;

    public CategoryTreePanel() {
        setLayout(new BorderLayout());

        rootCategory = new Category();
        rootCategory.setName("Root");

        DefaultMutableTreeNode rootNode = buildTreeNode(rootCategory);
        treeModel = new DefaultTreeModel(rootNode);

        tree = new JTree(treeModel);
        tree.setRootVisible(true);
        tree.setShowsRootHandles(true);
        tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);

        tree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
            if (selectedNode != null && selectionListener != null) {
                selectionListener.elementSelected((Element) selectedNode.getUserObject(), selectedNode, treeModel);
            }
        });

        initTreeRenderer();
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

    private void initContextMenu() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem deleteItem = new JMenuItem("Delete");
        deleteItem.addActionListener(e -> deleteSelected());
        menu.add(deleteItem);
        tree.setComponentPopupMenu(menu);
    }

    private void deleteSelected() {
        DefaultMutableTreeNode node = getSelectedNode();
        if (node == null || node == treeModel.getRoot()) return;

        Element element = (Element) node.getUserObject();
        if (element instanceof Category && !((Category) element).getChildren().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category is not empty!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected element?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) node.getParent();
        ((Category) parentNode.getUserObject()).removeChild(element);
        treeModel.removeNodeFromParent(node);
        tree.setSelectionPath(new TreePath(parentNode.getPath()));
    }

    // --- Add Category ---
    public void addCategory() {
        DefaultMutableTreeNode selectedNode = getSelectedNode();
        if (selectedNode == null) selectedNode = (DefaultMutableTreeNode) treeModel.getRoot();

        Element parentElement = (Element) selectedNode.getUserObject();
        if (!(parentElement instanceof Category)) {
            selectedNode = (DefaultMutableTreeNode) selectedNode.getParent();
            parentElement = (Element) selectedNode.getUserObject();
        }

        Category newCat = new Category();
        newCat.setName("New Category");
        ((Category) parentElement).addChild(newCat);

        DefaultMutableTreeNode newNode = buildTreeNode(newCat);
        treeModel.insertNodeInto(newNode, selectedNode, selectedNode.getChildCount());
        tree.scrollPathToVisible(new TreePath(newNode.getPath()));
        tree.setSelectionPath(new TreePath(newNode.getPath()));
    }

    // --- Add Entity ---
    public void addEntity() {
        DefaultMutableTreeNode selectedNode = getSelectedNode();
        if (selectedNode == null) selectedNode = (DefaultMutableTreeNode) treeModel.getRoot();

        Element parentElement = (Element) selectedNode.getUserObject();
        if (!(parentElement instanceof Category)) {
            selectedNode = (DefaultMutableTreeNode) selectedNode.getParent();
            parentElement = (Element) selectedNode.getUserObject();
        }

        Entity newEntity = new Entity();
        newEntity.setName("New Entity");
        ((Category) parentElement).addChild(newEntity);

        DefaultMutableTreeNode newNode = buildTreeNode(newEntity);
        treeModel.insertNodeInto(newNode, selectedNode, selectedNode.getChildCount());
        tree.scrollPathToVisible(new TreePath(newNode.getPath()));
        tree.setSelectionPath(new TreePath(newNode.getPath()));
    }

    // --- Save Category ---
    public void saveCategory() {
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

            DefaultMutableTreeNode rootNode = (DefaultMutableTreeNode) treeModel.getRoot();
            DefaultMutableTreeNode newNode = buildTreeNode(loaded);
            treeModel.insertNodeInto(newNode, rootNode, rootNode.getChildCount());
            tree.scrollPathToVisible(new TreePath(newNode.getPath()));

            JOptionPane.showMessageDialog(this, "Category loaded successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load: " + ex.getMessage());
        }
    }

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


    @Override
    public void addListener(final ElementEventListener listener) {
        //super.addNotify();
        EventDispatcher.getInstance().addListener(listener);
    }

    @Override
    public void removeListener(final ElementEventListener listener) {
        EventDispatcher.getInstance().removeListener(listener);
        //super.removeNotify();
    }


    @Override
    public void elementChanged(final ElementEvent event) {
        if (event == null) return;

        SwingUtilities.invokeLater(() -> {
            try {
                Element element = null;
                try {
                    Object src = event.getSource();
                    if (src instanceof Element)
                        element = event.getSource();
                } catch (Throwable ignored) {}

                // Falls ein Element mitgeliefert wurde, wähle dieses im Baum aus (sofern vorhanden)
                if (element != null) {
                    DefaultMutableTreeNode found = findNode(element);
                    if (found != null) {
                        treeModel.nodeChanged(found);
                        TreePath path = new TreePath(found.getPath());
                        tree.setSelectionPath(path);
                        tree.scrollPathToVisible(path);
                    }
                } else {
                    // Fallback: reload eigenes Model
                    treeModel.reload();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private DefaultMutableTreeNode findNode(final Element element) {
        if (element == null || treeModel == null) return null;
        Object rootObj = treeModel.getRoot();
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
