package model;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.Objects;

/**
 * Basisklasse für alle Elemente im Passwort-Manager.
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
        String old = this.name;
        this.name = name;
        // Nur bei tatsächlicher Änderung ein Event senden
        if (!Objects.equals(old, name)) {
            try {
                EventDispatcher.getInstance().dispatch(new ElementEvent(this,"name",old,name));
            } catch (Throwable ignored) {}
        }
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

    @Override
    public String toString() {
        return name;
    }
}
