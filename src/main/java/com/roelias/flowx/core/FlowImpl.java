package com.roelias.flowx.core;

import com.roelias.flowx.Flow;
import com.roelias.flowx.api.EventBus;
import com.roelias.flowx.api.Store;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Thread-safe singleton implementation of Flow.
 * Acts as a centralized registry for Stores and EventBuses.
 */
public class FlowImpl implements Flow {
    private static final Logger LOGGER = Logger.getLogger(FlowImpl.class.getName());

    // Singleton instance with thread-safe initialization (Bill Pugh Singleton)
    private static class Holder {
        static final FlowImpl INSTANCE = new FlowImpl();
    }

    public static FlowImpl getInstance() {
        return Holder.INSTANCE;
    }

    // Thread-safe registries of stores and buses
    private final Map<String, Store> stores = new ConcurrentHashMap<>();
    private final Map<String, EventBus> buses = new ConcurrentHashMap<>();

    // Private constructor for singleton
    private FlowImpl() {
        LOGGER.info("FlowX initialized");
    }

    @Override
    public Store store(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Store name cannot be null or empty");
        }

        // computeIfAbsent is thread-safe and atomic
        return stores.computeIfAbsent(name, k -> {
            LOGGER.fine("Creating new Store: " + name);
            return new StoreImp(name);
        });
    }

    @Override
    public EventBus bus(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("EventBus name cannot be null or empty");
        }

        // computeIfAbsent is thread-safe and atomic
        return buses.computeIfAbsent(name, k -> {
            LOGGER.fine("Creating new EventBus: " + name);
            return new EventBusImpl(name);
        });
    }

    @Override
    public void clearBus(String name) {
        if (name == null) {
            throw new IllegalArgumentException("EventBus name cannot be null");
        }

        EventBus bus = buses.remove(name);
        if (bus != null) {
            bus.clear();
            LOGGER.info("Cleared and removed EventBus: " + name);
        }
    }

    @Override
    public void clearStore(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Store name cannot be null");
        }

        Store store = stores.remove(name);
        if (store != null) {
            store.clear();
            LOGGER.info("Cleared and removed Store: " + name);
        }
    }

    @Override
    public void clearAll() {
        LOGGER.info("Clearing all Stores and EventBuses...");

        // Clear all stores
        stores.values().forEach(Store::clear);
        stores.clear();

        // Clear all buses
        buses.values().forEach(EventBus::clear);
        buses.clear();

        LOGGER.info("FlowX cleared");
    }
}
