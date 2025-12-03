package model;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.ArrayList;
import java.util.List;

public class Category extends Element {
    @JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, include = JsonTypeInfo.As.PROPERTY, property = "@class")
    private List<Element> children = new ArrayList<>();

    public Category() {
        super();
    }

    public Category(String name) {
        super(name);
    }

    public List<Element> getChildren() {
        return children;
    }

    public void setChildren(List<Element> children) {
        this.children = children;
    }

    public void addChild(Element element) {
        this.children.add(element);
    }

    public void removeChild(Element element) {
        this.children.remove(element);
    }

    /**
     * Returns a string representation of the Category, including its name and children.
     * Uses indentation to represent the structure of the object.
     *
     * @return A formatted string representation of the Category and its children.
     */
    @Override
    public String toString() {
        return toStringHelper(this, 0);  // Call the helper method to handle indentation
    }

    private String toStringHelper(Category category, int indentLevel) {
        StringBuilder sb = new StringBuilder();
        String indent = "  ".repeat(indentLevel);  // Create indentation with two spaces per level
        sb.append(String.format("%sCategory: %s\n", indent, category.getName()));  // Print category name with indentation

        // If the category has children, recursively print them with increased indentation
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            for (Element child : category.getChildren()) {
                sb.append("  ".repeat(indentLevel + 1));  // Indentation for child elements
                sb.append(child.toString()).append("\n");  // Print the child element's toString
            }
        }

        return sb.toString(); // No extra newlines here
    }





}
