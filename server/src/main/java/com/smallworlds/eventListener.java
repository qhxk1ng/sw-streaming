package com.smallworlds;

import org.red5.server.api.event.IEvent;
import org.red5.server.api.event.IEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class eventListener implements IEventListener
{
    private static final Logger log = LoggerFactory.getLogger(eventListener.class);

    @Override
    public void notifyEvent(IEvent event)
    {
        log.debug("Event received: {}", event);
    }

}
