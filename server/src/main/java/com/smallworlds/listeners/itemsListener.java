package com.smallworlds.listeners;

import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IAttributeStore;
import org.red5.server.api.so.ISharedObjectBase;
import org.red5.server.api.so.ISharedObjectListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class itemsListener extends MultiThreadedApplicationAdapter implements ISharedObjectListener
{
    private static Logger log = LoggerFactory.getLogger(itemListener.class);

    /**
     * Called when a client connects to a shared object.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectConnect(ISharedObjectBase so) {
        log.info("onSharedObjectConnect {}" ,so.toString());

    }

    /**
     * Called when a client disconnects from a shared object.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectDisconnect(ISharedObjectBase so) {
        log.info("onSharedObjectDisconnect {}" ,so);
    }

    /**
     * Called when a shared object attribute is updated.
     *
     * @param so    the shared object
     * @param key   the name of the attribute
     * @param value the value of the attribute
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, String key, Object value) {
//        log.info("onSharedObjectUpdate {} {}" ,key, value);
    }

    /**
     * Called when multiple attributes of a shared object are updated.
     *
     * @param so     the shared object
     * @param values the new attributes of the shared object
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, IAttributeStore values) {
//        log.info("onSharedObjectUpdate {}" ,values);
    }

    /**
     * Called when multiple attributes of a shared object are updated.
     *
     * @param so     the shared object
     * @param values the new attributes of the shared object
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, Map<String, Object> values) {
//        log.info("onSharedObjectUpdate {}" ,values);
    }

    /**
     * Called when an attribute is deleted from the shared object.
     *
     * @param so  the shared object
     * @param key the name of the attribute to delete
     */
    @Override
    public void onSharedObjectDelete(ISharedObjectBase so, String key) {
        log.info("onSharedObjectDelete {} {}" ,key, so);
    }

    /**
     * Called when all attributes of a shared object are removed.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectClear(ISharedObjectBase so) {
        log.info("onSharedObjectClear");
    }

    /**
     * Called when a shared object method call is sent.
     *
     * @param so     the shared object
     * @param method the method name to call
     * @param params the arguments
     */
    @Override
    public void onSharedObjectSend(ISharedObjectBase so, String method, List<?> params) {
        log.info("onSharedObjectSend {}{}" ,method , params);
    }
}
