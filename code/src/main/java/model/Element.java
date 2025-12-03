package model;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.Objects;

/**
 * Basisklasse für alle Elemente im Passwortmanager.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, include = JsonTypeInfo.As.PROPERTY, property = "@class")
public abstract class Element {
    private String name;

    public Element() {
    }

    public Element(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Element)) return false;
        Element element = (Element) o;
        return Objects.equals(name, element.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    /**
     * Returns a string representation of the element's name.
     * Subclasses can override this to include more information.
     */
    @Override
    public String toString() {
        return String.format("Element: %s", getName());
    }
}
