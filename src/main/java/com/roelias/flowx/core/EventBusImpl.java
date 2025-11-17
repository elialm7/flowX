package com.roelias.flowx.core;

import com.roelias.flowx.api.EventBus;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Thread-safe implementation of EventBus using concurrent structures.
 */
class EventBusImpl implements EventBus {
    private static final Logger LOGGER = Logger.getLogger(EventBusImpl.class.getName());

    // Thread-safe storage of listeners by event type
    // CopyOnWriteArrayList is ideal for the "write-little, read-a-lot" pattern
    private final Map<Class<?>, CopyOnWriteArrayList<Consumer<?>>> listeners = new ConcurrentHashMap<>();

    private final String name;

    EventBusImpl(String name) {
        this.name = name;
    }

    @Override
    public <T> void post(T event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        Class<?> eventType = event.getClass();

        // Get the listeners for this event type
        CopyOnWriteArrayList<Consumer<?>> eventListeners = listeners.get(eventType);

        if (eventListeners == null || eventListeners.isEmpty()) {
            LOGGER.fine(String.format("EventBus '%s': No listeners for event type %s",
                    name, eventType.getName()));
            return;
        }

        // Notify all listeners
        // CopyOnWriteArrayList allows safe iteration even if listeners are modified
        for (Consumer<?> listener : eventListeners) {
            try {
                @SuppressWarnings("unchecked")
                Consumer<T> typedListener = (Consumer<T>) listener;
                typedListener.accept(event);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE,
                        String.format("EventBus '%s': Error executing listener for event type %s",
                                name, eventType.getName()), e);
            }
        }
    }

    @Override
    public <T> void on(Class<T> eventType, Consumer<T> listener) {
        if (eventType == null) {
            throw new IllegalArgumentException("EventType cannot be null");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }

        // Register the listener
        listeners.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(listener);

        LOGGER.fine(String.format("EventBus '%s': Registered listener for event type %s",
                name, eventType.getName()));
    }

    @Override
    public <T> void off(Class<T> eventType, Consumer<T> listener) {
        if (eventType == null) {
            throw new IllegalArgumentException("EventType cannot be null");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }

        CopyOnWriteArrayList<Consumer<?>> eventListeners = listeners.get(eventType);

        if (eventListeners != null) {
            boolean removed = eventListeners.remove(listener);

            // Clean the list if it's empty
            if (eventListeners.isEmpty()) {
                listeners.remove(eventType);
            }

            if (removed) {
                LOGGER.fine(String.format("EventBus '%s': Removed listener for event type %s",
                        name, eventType.getName()));
            } else {
                LOGGER.warning(String.format("EventBus '%s': Listener not found for event type %s",
                        name, eventType.getName()));
            }
        }
    }

    @Override
    public void clear() {
        listeners.clear();
        LOGGER.info(String.format("EventBus '%s': All listeners cleared", name));
    }
}
