package com.roelias.flowx.api;
/**
 * Contract returned by 'Store.observe()' to manage the lifecycle.
 */
public interface Subscription {
    /**
     * Cancels the subscription.
     * The associated listener will stop receiving updates.
     */
    void unsubscribe();
}

