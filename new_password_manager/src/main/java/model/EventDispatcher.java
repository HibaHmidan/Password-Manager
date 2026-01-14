package model;

import gui.ElementEventListener;

import javax.swing.*;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Verteiler für ElementEvent-Listener.
 * Thread-safe; ruft Listener auf dem EDT auf.
 */
public final class EventDispatcher implements ElementEventListener {

    private final CopyOnWriteArrayList<ElementEventListener> listeners = new CopyOnWriteArrayList<>();

    private EventDispatcher() {}

    private static class Holder {
        private static final EventDispatcher INSTANCE = new EventDispatcher();
    }

    public static EventDispatcher getInstance() {
        return Holder.INSTANCE;
    }

    @Override
    public void addListener(ElementEventListener listener) {
        Objects.requireNonNull(listener, "listener must not be null");
        listeners.addIfAbsent(listener);
    }

    @Override
    public void removeListener(ElementEventListener listener) {
        Objects.requireNonNull(listener, "listener must not be null");
        listeners.remove(listener);
    }

    @Override
    public void elementChanged(ElementEvent event) {
        dispatch(event);
    }

    public void clearListeners() {
        listeners.clear();
    }

    public boolean hasListeners() {
        return !listeners.isEmpty();
    }

    /**
     * Dispatch des Events: garantiert Aufruf der Listener auf dem EDT.
     */
    public void dispatch(final ElementEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        if (!hasListeners()) return;

        Runnable r = () -> {
            for (ElementEventListener l : listeners) {
                try {
                    l.elementChanged(event);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
        } else {
            SwingUtilities.invokeLater(r);
        }
    }
}

