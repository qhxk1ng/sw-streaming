package com.smallworlds.listeners;

import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IAttributeStore;
import org.red5.server.api.Red5;
import org.red5.server.api.so.ISharedObject;
import org.red5.server.api.so.ISharedObjectBase;
import org.red5.server.api.so.ISharedObjectListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class avatarControllerListener extends MultiThreadedApplicationAdapter implements ISharedObjectListener
{
    private static Logger log = LoggerFactory.getLogger(avatarControllerListener.class);

    @Override
    public void onSharedObjectConnect(ISharedObjectBase so) {
        log.info("onSharedObjectConnect {}", so);
    }

    @Override
    public void onSharedObjectDisconnect(ISharedObjectBase so) {

    }

    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, String key, Object value) {
        log.info("onSharedObjectUpdate {} {} {}", so, key, value);
    }

    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, IAttributeStore values) {
        log.info("onSharedObjectUpdate {} {}", so, values);
    }

    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, Map<String, Object> values) {
        log.info("onSharedObjectUpdate {} {}", so, values);
    }

    @Override
    public void onSharedObjectDelete(ISharedObjectBase so, String key) {
        log.info("onSharedObjectDelete {} {}", so, key);
    }

    @Override
    public void onSharedObjectClear(ISharedObjectBase so) {
        log.info("onSharedObjectClear {}", so);
    }

    @Override
    public void onSharedObjectSend(ISharedObjectBase so, String method, List<?> params) {
        log.info("onSharedObjectSend {} {} {}", so, method, params);
        if (method.equals("waken")) {
            so.setAttribute("waken", params.get(0));
            String itemId = params.get(0).toString();
            ISharedObject itemsC = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatars.Controller");
//            if (itemsC.hasAttribute("waken")) {
//                itemsC.setDirty("waken");
//                itemsC.removeAttribute("waken");
//            }
            itemsC.setAttribute("waken", itemId);
            itemsC.setDirty("waken");
        }
    }
}
