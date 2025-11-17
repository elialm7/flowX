package com.roelias.flowx.api;

import java.util.function.Consumer;
/**
 * A reactive state container (key-value map).
 */
public interface Store {

    /**
     * Sets a value for a key.
     * This synchronously notifies all observers
     * registered for this key.
     *
     * @param key   The state key.
     * @param value The new value.
     */
    <T> void set(String key, T value);

    /**
     * Gets the current value of a key with type checking.
     * Does not subscribe to changes.
     *
     * @throws ClassCastException if the stored type does not match.
     */
    <T> T get(String key, Class<T> type);

    /**
     * Gets the current value or a default value if it does not exist.
     * Does not subscribe to changes.
     */
    <T> T getOrDefault(String key, Class<T> type, T defaultValue);

    /**
     * Observes a key for changes.
     * 1. The listener is executed immediately with the current value (if it exists).
     * 2. The listener is executed again every time 'set(key, ...)' is called.
     *
     * @param key      The key to observe.
     * @param type     The expected data type.
     * @param listener The callback to execute with the value.
     * @return A Subscription that must be used to remove/clean the listener.
     */
    <T> Subscription observe(String key, Class<T> type, Consumer<T> listener);

    /**
     * Removes a key and its value from the Store.
     * Observers are notified with a 'null' value.
     */
    void remove(String key);

    /**
     * Clears all keys, values, and observers from this Store.
     */
    void clear();
}
