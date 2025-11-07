package com.smallworlds.util;

import com.smallworlds.SwmsCore;
import com.smallworlds.daoimpl.UserDaoImpl;
import com.smallworlds.entities.User;
import org.jooq.types.UInteger;
import org.red5.io.amf3.ByteArray;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.so.ISharedObject;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static com.smallworlds.HandlerChat.notificationMessage;
import static com.smallworlds.SwmsCore.sessionCheck;
import static com.smallworlds.db.api.Tables.USERS;
import static com.smallworlds.util.ConnectionConfiguration.WEBSITE;

public class dsUtils extends MultiThreadedApplicationAdapter {
    public static boolean invalidSession() {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        User loggedInUser = UserDaoImpl.selectBySWSID(session);
        assert loggedInUser != null;
        int uid = loggedInUser.getId();
        return sessionCheck(uid, session);
    }
    public static int uid() {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        User loggedInUser = UserDaoImpl.selectBySWSID(session);
        assert loggedInUser != null;
        return loggedInUser.getId();
    }
    public static String swsId() {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        User loggedInUser = UserDaoImpl.selectBySWSID(session);
        assert loggedInUser != null;
        return loggedInUser.getSWSID();
    }

    public static String createGuid() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }

    private static final byte[] HEX_ARRAY = "0123456789ABCDEF".getBytes(StandardCharsets.US_ASCII);
    public static String bytesToHex(ByteArray bytes)
    {
        byte[] hexChars = new byte[bytes.length() * 2];
        for (int j = 0; j < bytes.length(); j++) {
            int v = bytes.readByte() & 0xFF;
            hexChars[j * 2] = HEX_ARRAY[v >>> 4];
            hexChars[j * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars, StandardCharsets.UTF_8);
    }

    public static User getUser() {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        UserDaoImpl user = new UserDaoImpl();
        return UserDaoImpl.selectBySWSID(session);
    }

    public static String aid()
    {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        UserDaoImpl user = new UserDaoImpl();
        User loggedInUser = UserDaoImpl.selectBySWSID(session);
        assert loggedInUser != null;
        return String.valueOf(UserDaoImpl.getUserByIdString(UInteger.valueOf(loggedInUser.getId()), USERS.DEFAULTAVATAR));
    }

    public static String url()
    {
        return WEBSITE + "/local/swds/gateway;jsessionid=" + Red5.getConnectionLocal().getAttribute("session");
    }

    public void updateBalances(Boolean cp)
    {
        Date now = new Date();
        Object[] goldUpdate = new Object[]{notificationMessage(null, "balanceUpdate", false, now, "hidden")};
        Object[] cpUpdate = new Object[]{notificationMessage(null, "cpUpdate", false, now, "hidden")};
        SwmsCore.globalScope.getClientConnections().stream().filter(c -> c.getClient().getAttribute("avatarId").equals(aid())).forEach(
                // get connection of c
                c ->
                {
                    ISharedObject avatarSO = getSharedObject(c.getScope(), "Avatars");
                    ISharedObject aviSO = getSharedObject(c.getScope(), "Avatar." + aid());

                    if (cp.equals(true)) {
                        avatarSO.sendMessage("onChat", List.of(cpUpdate));
                        avatarSO.sendMessage("onChat", List.of(goldUpdate));
                        avatarSO.setDirty(aid());

                    }
                    else
                    {
                        avatarSO.sendMessage("onChat", List.of(goldUpdate));
                        aviSO.setDirty("gold");
                        avatarSO.setDirty(aid());
                    }
                }
        );
    }
}
