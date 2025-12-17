package model;

import java.util.Objects;

/**
 * Repräsentiert eine Änderung an einem Feld (Property) eines Element-Objekts.
 * Kann für beliebige Felder von Element verwendet werden.
 */
public final class ElementEvent {
    private final Element source;
    private final String propertyName;
    private final Object oldValue;
    private final Object newValue;

    ElementEvent(Element source, String propertyName, Object oldValue, Object newValue) {
            this.source = Objects.requireNonNull(source, "source must not be null");
        this.propertyName = Objects.requireNonNull(propertyName, "propertyName must not be null");
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    /**
     * Generische Factory-Methode.
     */
    public static ElementEvent create(Element source, String propertyName, Object oldValue, Object newValue) {
        return new ElementEvent(source, propertyName, oldValue, newValue);
    }

    /**
     * Convenience-Methode für Änderungen des Namensfeldes.
     */
    public static ElementEvent forNameChange(Element source, String oldName, String newName) {
        return create(source, "name", oldName, newName);
    }

    public Element getSource() {
        return source;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public Object getOldValue() {
        return oldValue;
    }

    public Object getNewValue() {
        return newValue;
    }

    @Override
    public String toString() {
        return "ElementEvent{" +
                "source=" + (source == null ? "null" : source.getName()) +
                ", propertyName='" + propertyName + '\'' +
                ", oldValue=" + oldValue +
                ", newValue=" + newValue +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ElementEvent)) return false;
        ElementEvent that = (ElementEvent) o;
        return Objects.equals(source, that.source) &&
                Objects.equals(propertyName, that.propertyName) &&
                Objects.equals(oldValue, that.oldValue) &&
                Objects.equals(newValue, that.newValue)
        ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(source, propertyName, oldValue, newValue);
    }
}

