
package gui;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import model.Element;

@FunctionalInterface
public interface TreeSelectionListener {
    void elementSelected(Element element, DefaultMutableTreeNode node, DefaultTreeModel treeModel);
}
