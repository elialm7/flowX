package com.roelias.flowx.api;

import java.util.function.Consumer;

/**
 * An event bus for commands and actions (Publish–Subscribe).
 */
public interface EventBus {

    /**
     * Publishes an event/command on the bus.
     * All subscribers registered for the event's Class type
     * will be notified synchronously.
     */
    <T> void post(T event);

    /**
     * Subscribes to a specific type of event/command.
     *
     * @param eventType The .class of the event to listen for.
     * @param listener  The callback to execute when the event is received.
     */
    <T> void on(Class<T> eventType, Consumer<T> listener);

    /**
     * Unsubscribes a specific listener for a given event type.
     */
    <T> void off(Class<T> eventType, Consumer<T> listener);

    /**
     * Clears all listeners from this EventBus.
     */
    void clear();
}
