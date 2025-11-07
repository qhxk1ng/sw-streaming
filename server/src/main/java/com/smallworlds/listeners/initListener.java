package com.smallworlds.listeners;

import org.red5.server.api.IAttributeStore;
import org.red5.server.api.so.ISharedObjectBase;
import org.red5.server.api.so.ISharedObjectListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class initListener implements ISharedObjectListener {
    private static Logger log = LoggerFactory.getLogger(initListener.class);

    /**
     * Called when a client connects to a shared object.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectConnect(ISharedObjectBase so) {
        log.info("Shared object {} is connected ", so.toString());
    }

    /**
     * Called when a client disconnects from a shared object.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectDisconnect(ISharedObjectBase so) {
        log.info("Shared object {} is disconnected ", so.toString());
    }

    /**
     * Called when a shared object attribute is updated.
     *
     * @param so    the shared object
     * @param key   the name of the attribute
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, String key, Object value) {
        log.info("Shared object {} property {} is updated to {} ", so.toString(), key, value);

    }

    /**
     * Called when multiple attributes of a shared object are updated.
     *
     * @param so     the shared object
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, IAttributeStore values) {
    log.info("Shared object {} is updated to {} ", so.toString(), values);
    }

    /**
     * Called when multiple attributes of a shared object are updated.
     *
     * @param so     the shared object
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, Map<String, Object> values) {
    log.info("Shared object {} is updated to {} ", so.toString(), values);

    }

    /**
     * Called when an attribute is deleted from the shared object.
     *
     * @param so  the shared object
     */
    @Override
    public void onSharedObjectDelete(ISharedObjectBase so, String key) {
        log.info("Shared object {} property {} is deleted ", so.toString(), key);
    }

    /**
     * Called when all attributes of a shared object are removed.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectClear(ISharedObjectBase so) {
log.info("Shared object {} is cleared ", so.toString());
    }

    /**
     * Called when a shared object method call is sent.
     *
     * @param so     the shared object
     * @param method the method name to call
     */
    @Override
    public void onSharedObjectSend(ISharedObjectBase so, String method, List<?> params) {
        log.info("Shared object {} method {} is called with params {} ", so.toString(), method, params);
    }

}
