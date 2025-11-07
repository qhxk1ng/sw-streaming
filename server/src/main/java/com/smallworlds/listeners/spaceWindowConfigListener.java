package com.smallworlds.listeners;

import org.red5.server.api.IAttributeStore;
import org.red5.server.api.so.ISharedObjectBase;
import org.red5.server.api.so.ISharedObjectListener;
import com.smallworlds.daoimpl.SpacesDaoImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class spaceWindowConfigListener implements ISharedObjectListener
{
    private static Logger log = LoggerFactory.getLogger(spaceWindowConfigListener.class);

    /**
     * Called when a client connects to a shared object.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectConnect(ISharedObjectBase so) {

    }

    /**
     * Called when a client disconnects from a shared object.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectDisconnect(ISharedObjectBase so) {

    }

    /**
     * Called when a shared object attribute is updated.
     *
     * @param so    the shared object
     * @param key   the name of the attribute
     * @param value
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, String key, Object value) {
        log.info("Shared object {} property {} is updated to {} ", so.toString(), key, value);
        SpacesDaoImpl spaceDao = new SpacesDaoImpl();
        String itemDat = so.toString().substring(so.toString().indexOf("Space."), so.toString().indexOf(".WindowWidgetConfig"));
        Object sid = itemDat.replace("Space.", "");

        spaceDao.updateWindowWidget(sid, value);
    }

    /**
     * Called when multiple attributes of a shared object are updated.
     *
     * @param so     the shared object
     * @param values
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, IAttributeStore values) {

    }

    /**
     * Called when multiple attributes of a shared object are updated.
     *
     * @param so     the shared object
     * @param values
     */
    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, Map<String, Object> values) {

    }

    /**
     * Called when an attribute is deleted from the shared object.
     *
     * @param so  the shared object
     * @param key
     */
    @Override
    public void onSharedObjectDelete(ISharedObjectBase so, String key) {

    }

    /**
     * Called when all attributes of a shared object are removed.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectClear(ISharedObjectBase so) {

    }

    /**
     * Called when a shared object method call is sent.
     *
     * @param so     the shared object
     * @param method the method name to call
     * @param params
     */
    @Override
    public void onSharedObjectSend(ISharedObjectBase so, String method, List<?> params) {

    }
}
