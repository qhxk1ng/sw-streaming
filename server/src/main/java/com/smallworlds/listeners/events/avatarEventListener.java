package com.smallworlds.listeners.events;

import org.red5.server.api.event.IEvent;
import org.red5.server.api.event.IEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class avatarEventListener implements IEventListener {
    
    private static final Logger log = LoggerFactory.getLogger(avatarEventListener.class);

    public void dispatchEvent(IEvent event) {
        log.debug("Avatar event listener dispatching event: {}", event.getType());
    }
    
    public void purchaseComplete(IEvent event) {
        log.info("Purchase completed: {}", event.getType());
    }
    
    public void ItemPurchasedEvent(IEvent event) {
        log.info("Item purchased event: {}", event.getType());
    }

    /**
     * Notify of event.
     *
     * @param event the event object
     */
    @Override
    public void notifyEvent(IEvent event) {
        log.debug("Avatar event listener - type: {}, data: {}", event.getType(), event);
    }
}
