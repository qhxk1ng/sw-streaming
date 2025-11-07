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

//import static org.red5.server.plugin.examples.swms.SwmsCore.roomScope;

public class avatarListener extends MultiThreadedApplicationAdapter implements ISharedObjectListener
{
    private static Logger log = LoggerFactory.getLogger(avatarListener.class);
    private int userId;
//    private final String avatarId;

//    public avatarListener(String avatarI)
//    {
//        avatarId = avatarI;
//    }

    /**
     * Called when a client connects to a shared object.
     *
     * @param so the shared object
     */
    @Override
    public void onSharedObjectConnect(ISharedObjectBase so)
    {
        log.info("Avatar connected");
//        AvatarsDaoImpl avatardb = new AvatarsDaoImpl();
//        avatardb.getAvatarsFromID(roomScope, Integer.parseInt(String.valueOf(userId)));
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
//        log.info("Avatar updated {}{}{}",so, key, value);
//        ISharedObject aviController = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatars.Controller");
        // Commented out the above code due to crashes
//            avi.setDirty("pos");


////            so.setAttribute("pos", value);
//            setPos(value, aid);

    }

    public void setPos(Object pos, String avatarId)
    {
        ISharedObject avatars = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatars");
        ISharedObject avi = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatar." + avatarId);
        avatars.setDirty(avatarId);
//        avi.setDirty("pos");
//        avi.setAttribute("pos", pos);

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
