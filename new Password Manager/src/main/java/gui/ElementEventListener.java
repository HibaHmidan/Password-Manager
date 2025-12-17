package gui;

import model.ElementEvent;

public interface ElementEventListener {
    void addListener(ElementEventListener listener);

    void removeListener(ElementEventListener listener);

    void elementChanged(ElementEvent event);
}
