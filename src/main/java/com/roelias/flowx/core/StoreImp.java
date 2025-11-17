package com.roelias.flowx.core;

import com.roelias.flowx.api.Store;
import com.roelias.flowx.api.Subscription;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Thread-safe implementation of Store using concurrent structures.
 */
class StoreImp implements Store {
    private static final Logger LOGGER = Logger.getLogger(StoreImp.class.getName());

    // Thread-safe storage of values
    private final Map<String, Object> values = new ConcurrentHashMap<>();

    // Thread-safe storage of observers
    // CopyOnWriteArrayList is ideal for the "write-little, read-much" pattern
    private final Map<String, CopyOnWriteArrayList<ObserverWrapper<?>>> observers = new ConcurrentHashMap<>();

    private final String name;

    StoreImp(String name) {
        this.name = name;
    }

    @Override
    public <T> void set(String key, T value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        // Store the value
        values.put(key, value);

        // Notify all observers
        notifyObservers(key, value);
    }

    @Override
    public <T> T get(String key, Class<T> type) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }

        Object value = values.get(key);
        if (value == null) {
            return null;
        }

        // Type-safe cast
        if (!type.isInstance(value)) {
            throw new ClassCastException(
                    String.format(
                            "Store '%s': Key '%s' stores type %s but expected %s",
                            name, key, value.getClass().getName(), type.getName()
                    )
            );
        }

        return type.cast(value);
    }

    @Override
    public <T> T getOrDefault(String key, Class<T> type, T defaultValue) {
        try {
            T value = get(key, type);
            return value != null ? value : defaultValue;
        } catch (ClassCastException e) {
            LOGGER.log(Level.WARNING, "Type mismatch for key: " + key, e);
            return defaultValue;
        }
    }

    @Override
    public <T> Subscription observe(String key, Class<T> type, Consumer<T> listener) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }

        // Create wrapper for the observer
        ObserverWrapper<T> wrapper = new ObserverWrapper<>(type, listener);

        // Register observer
        observers.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>()).add(wrapper);

        // Immediately deliver the current value if it exists
        Object currentValue = values.get(key);
        if (currentValue != null) {
            try {
                if (type.isInstance(currentValue)) {
                    listener.accept(type.cast(currentValue));
                } else {
                    LOGGER.warning(String.format(
                            "Store '%s': Initial value for key '%s' has type %s but expected %s",
                            name, key, currentValue.getClass().getName(), type.getName()
                    ));
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error executing observer for key: " + key, e);
            }
        }

        // Return subscription to allow listener cleanup
        return () -> {
            CopyOnWriteArrayList<ObserverWrapper<?>> list = observers.get(key);
            if (list != null) {
                list.remove(wrapper);
                // Clean the map if list becomes empty
                if (list.isEmpty()) {
                    observers.remove(key);
                }
            }
        };
    }

    @Override
    public void remove(String key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        values.remove(key);

        // Notify observers with null
        notifyObservers(key, null);
    }

    @Override
    public void clear() {
        values.clear();
        observers.clear();
    }

    /**
     * Notifies all observers registered for a specific key.
     */
    private <T> void notifyObservers(String key, T value) {
        CopyOnWriteArrayList<ObserverWrapper<?>> list = observers.get(key);
        if (list == null || list.isEmpty()) {
            return;
        }

        // Iteration is safe (CopyOnWriteArrayList handles it)
        for (ObserverWrapper<?> wrapper : list) {
            try {
                wrapper.notify(value);
            } catch (Exception e) {
                LOGGER.log(
                        Level.SEVERE,
                        String.format("Store '%s': Error notifying observer for key '%s'", name, key),
                        e
                );
            }
        }
    }

    /**
     * Internal wrapper for observers with type validation.
     */
    private static class ObserverWrapper<T> {
        private final Class<T> type;
        private final Consumer<T> listener;

        ObserverWrapper(Class<T> type, Consumer<T> listener) {
            this.type = type;
            this.listener = listener;
        }

        @SuppressWarnings("unchecked")
        void notify(Object value) {
            if (value == null) {
                // Allow null values
                listener.accept(null);
            } else if (type.isInstance(value)) {
                listener.accept((T) value);
            } else {
                LOGGER.warning(String.format(
                        "Type mismatch: expected %s but got %s",
                        type.getName(), value.getClass().getName()
                ));
            }
        }
    }
}
