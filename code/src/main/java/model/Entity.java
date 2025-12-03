package model;

/**
 * Eintrag im Passwortmanager, der Informationen speichert.
 */
public class Entity extends Element {
    private String password;
    private String information;

    public Entity() {
        super();
    }

    public Entity(String name, String information) {
        super(name);
        this.information = information;
    }
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getInformation() {
        return information;
    }

    public void setInformation(String information) {
        this.information = information;
    }

    /**
     * toString method for the Entity class.
     * This method will print the name of the entity.
     *
     * @return a string representation of the entity with just its name.
     */
    @Override
    public String toString() {
        return String.format("Entity: %s", getName());  // Only print name
    }
}
