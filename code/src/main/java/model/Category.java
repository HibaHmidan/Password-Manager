package model;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Kategorie im Passwortmanager, die weitere Elemente enthalten kann.
 */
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

    //@Override
    //public String toString() {
    //    return "Category{name='" + getName() + "', children=" + children + "}";
    //}
}
