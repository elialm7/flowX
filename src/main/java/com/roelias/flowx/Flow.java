package com.roelias.flowx;

import com.roelias.flowx.api.EventBus;
import com.roelias.flowx.api.Store;
import com.roelias.flowx.core.*;


/**
 * Singleton entry point for accessing Stores and EventBuses.
 */
public interface Flow {

    /**
     * Retrieves the singleton instance of Flow.
     */
    static Flow get() {
        return FlowImpl.getInstance();
    }

    /**
     * Gets or creates a named reactive Store.
     * It is a singleton; calls with the same name return the same instance.
     *
     * @param name Unique name of the Store (e.g., "user-session")
     * @return The Store instance.
     */
    Store store(String name);

    /**
     * Gets or creates a named EventBus.
     * It is a singleton; calls with the same name return the same instance.
     *
     * @param name Unique name of the channel (e.g., "system-commands")
     * @return The EventBus instance.
     */
    EventBus bus(String name);

    /**
     * Clears and removes all listeners from a named EventBus.
     */
    void clearBus(String name);

    /**
     * Clears and removes all state and observers from a named Store.
     */
    void clearStore(String name);

    /**
     * Global cleanup. Removes all Stores and all EventBuses.
     * Use during application shutdown.
     */
    void clearAll();
}
