package com.smallworlds.swds;

import com.smallworlds.SwmsCore;
import com.smallworlds.daoimpl.AvatarsDaoImpl;
import com.smallworlds.daoimpl.ItemsDaoImpl;
import com.smallworlds.daoimpl.UserDaoImpl;
import com.smallworlds.entities.User;
import com.smallworlds.entities.avatar.Avatars;
import com.smallworlds.listeners.itemListener;
import com.smallworlds.service.result.RecordSetResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.StringResult;
import com.smallworlds.service.result.UntypedRecordSetResult;
import com.smallworlds.service.result.mission.MissionKeys;
import com.smallworlds.service.result.user.LoginResult;
import com.smallworlds.userauth.settings.external.amf.result.UserSettingsResult;
import com.smallworlds.util.dsUtils;
import org.jooq.types.UInteger;
import org.red5.io.utils.ObjectMap;
import org.red5.logging.Red5LoggerFactory;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IClient;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.service.IServiceCapableConnection;
import org.red5.server.api.so.ISharedObject;
import org.red5.server.net.remoting.RemotingClient;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static com.smallworlds.HandlerChat.notificationMessage;
import static com.smallworlds.SwmsCore.sessionCheck;
import static com.smallworlds.db.api.Tables.AVATARS;
import static com.smallworlds.db.api.Tables.USERS;
import static com.smallworlds.service.errors.ErrorCodes.*;
import static com.smallworlds.util.ConnectionConfiguration.WEBSITE;
import static java.sql.JDBCType.NULL;
import static org.red5.server.api.service.ServiceUtils.invokeOnAllConnections;

public class ds extends MultiThreadedApplicationAdapter implements Ids {
    private final Logger log = Red5LoggerFactory.getLogger(ds.class);
    private SwmsCore swmsCore;
    static String url = WEBSITE + "/swds/gateway";
    RemotingClient client = new RemotingClient(url);
    public Object ping(Object[] params)
    {
        log.info("ping");
        log.info("params: {}", params);
        String session = String.valueOf(Red5.getConnectionLocal().getAttribute("session"));

        if (sessionCheck(Integer.parseInt(String.valueOf(dsUtils.uid())), session)) return new ServiceResult(false, SESSION_EXPIRED);

        return new ServiceResult();
    }

    @Override
    public boolean appStart(IScope app) {
//        this.appScope = app;
//		context = app.getContext();
        log.info("Application start {}", app);
        /* Add connection listener */
        // register client registry
//		IClientRegistry clientR;
//        globalScope = app;
//		clientRegistry = context.getClientRegistry();
        // new client connection

        return super.appStart(app);
    }

    @Override
    public boolean appConnect(IConnection conn, Object[] params) {
        log.info("Client connect {}", conn);
        return super.appConnect(conn, params);
    }
    public void testCall(Object[] params)
    {
        log.info("testCall");
        log.info("params: {}", params);
        String sessionId = (String) params[0];

        //append the session id to the url
        url = url + sessionId;
        log.info("url: {}", url);
        RemotingClient client = new RemotingClient(url);

    }
    // TODO
    public Object saveUserPersonal(Object[] params)
    {
        //param1 is email, param2 is old password, param3 is new password, param4 is userfName, param5 is userlName, param6 is userGender, param7 is userDOB
        return new ServiceResult();
    }
    public Object getLoggedInUser(Object[] params)
    {

        // get the request from the client and get the session from the request
        // get the session cookie from the session



//        Object[] args = new Object[]{"Hello world!"};
//        Object result = client.invokeMethod("ds.getLoggedInUser", params); // Now do something with the result
        //get cookie from 5080 http request
//        String cookie = Red5.getConnectionLocal().getAttribute("cookie").toString();
// read session cookie
        IConnection conn = Red5.getConnectionLocal();
        IScope scope = conn.getScope();
        System.out.println("conn: " + conn);
        System.out.println("conn: " + conn.getAttributeNames());
        conn.getHost();
        IClient client = conn.getClient();
        System.out.println("client: " + client);
        System.out.println("client: " + client.getAttributeNames());


//        conn.connect(Red5.getConnectionLocal().getScope());
        //login
    //change session


//        IServiceCapableConnection service = (IServiceCapableConnection) conn;

        System.out.println( conn.getAttributeNames());
        String session = String.valueOf( conn.getAttribute("session"));
        System.out.println("session: " + conn.getAttribute("session"));
        System.out.println(conn.getClientBytesRead());
//        new RemotingClient(url);
//        client.setCredentials();
        // get cookie from request
        // get http data from request
        // get session from http data
        // get session cookie from session

        // get user from session cookie
//        IContext context = (IContext) scope.getContext().getBean("web.context");
//        Object service = "user.balance.service";
//        IPendingServiceCall call = new PendingCall("user.balance", "getMyAccountBalances", new Object[]{});
//        context.getServiceInvoker().invoke(call, scope);
//        // client registry
//        ClientRegistry clientRegistry = (ClientRegistry) context.getClientRegistry();
//        clientRegistry.addClient(conn.getClient());
        //get cookies from request
//        String cookie = 
//        String cookie =
        log.info("getLoggedInUser - params {}", new Object[]{params});
//        IClient client = conn.getClient();
//        conn.setClient(client);
//        IScope scope = conn.getScope();

        UserDaoImpl user = new UserDaoImpl();
        AvatarsDaoImpl avatar = new AvatarsDaoImpl();
        User loggedInUser = UserDaoImpl.selectBySWSID(session);
        assert loggedInUser != null;
        String userId = String.valueOf(loggedInUser.getId());
        UInteger uid = UInteger.valueOf(loggedInUser.getId());
        String aid = String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.DEFAULTAVATAR));
        Boolean override = Boolean.valueOf(String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.OVERRIDECPRANKMINCL)));
        //local date time to date
        LocalDateTime localDateTime = (LocalDateTime) UserDaoImpl.getUserByIdLocalDateTime(uid, USERS.CREATED_AT);
        assert localDateTime != null;
        Date createdDate = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        ArrayList<Map<String,Object>> actionBar = UserDaoImpl.getActionBarItems(uid);
        String dobDay, dobMonth, dobYear;
        dobDay = String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.DOB_DAY));
        dobMonth = String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.DOB_MONTH));
        dobYear = String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.DOB_YEAR));
        //str to time
        //create date from timestamp

        Date dob = Date.from(LocalDate.of(Integer.parseInt(dobYear), Integer.parseInt(dobMonth )+1, Integer.parseInt(dobDay)).atStartOfDay(ZoneId.systemDefault()).toInstant());
        if (sessionCheck(Integer.parseInt(String.valueOf(uid)), session)) return new ServiceResult(false, SESSION_EXPIRED);
        return new LoginResult(session, (Number)UserDaoImpl.getUserByIdLong(uid, USERS.CITIZENPOINTS), (Number)UserDaoImpl.getUserByIdInt(uid, USERS.CITIZENLEVEL), override, Boolean.FALSE, Boolean.FALSE, Boolean.FALSE, Boolean.FALSE, new UserSettingsResult(true,true,true,0,true,false,false,0), String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.SELECTEDCPTHEMEKEY)),
                String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.SEX)), Boolean.TRUE, userId, avatar.getUserPermissions(Integer.parseInt(String.valueOf(uid))), (Number) UserDaoImpl.getUserByIdLong(uid, USERS.TOKENBALANCE), (Number)UserDaoImpl.getUserByIdLong(uid, USERS.GOLDBALANCE), Boolean.TRUE, String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.FIRSTNAME)), dob, createdDate,
                String.valueOf(UserDaoImpl.getUserByIdString(uid,USERS.LASTNAME)), String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.EMAIL)), Boolean.TRUE, String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.DEFAULTAVATAR)), String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.DEFAULTAVATAR)), actionBar, Boolean.FALSE, null);
    }

    public Object logout(Object[] params)
    {


        return new ServiceResult();
    }

    public Object viewLoyaltyChallengeTasksOfWorld(Object[] params)
    {
        return new UntypedRecordSetResult();
    }
    public Object updateActiveMissions(Object[] params)
    {

        //com.smallworlds.service.result.mission.UpdateActiveMissionsResult
        return new UntypedRecordSetResult();

    }
    public Object viewMyActiveMissions(Object[] params)
    {
        return new UntypedRecordSetResult();
    }
    public Object viewMyAvatarGroupsConcise(Object[] params)
    {
        return new RecordSetResult();
    }
    public Object viewUniversalTagClientScriptOfWorld(Object[] params)
    {
        return new ServiceResult();
    }


    // ADD, SAVE, DELETE, TEST
    public Object addMissionChain(Object[] params)
    {
        return new StringResult("1");
    }
    public Object addMission(Object[] params)
    {
        return new StringResult("1");
    }
    public Object saveMission(Object[] params)
    {
        return new ServiceResult();
    }
    public Object saveMissionChain(Object[] params)
    {
        return new ServiceResult();
    }

    public Object deleteMissionChain(Object[] params)
    {
        return new ServiceResult();
    }
    public Object deleteMission(Object[] params)
    {
        return new ServiceResult();
    }

    public Object testMission(Object[] params)
    {
        return new ServiceResult();
    }

    // VIEW
    public Object viewMyCustomMissionChains(Object[] params)
        {
            if (!dsUtils.invalidSession()) return new ServiceResult(false, SESSION_EXPIRED);
            if (params != null ) {
                if (params.length == 1)
                    return new UntypedRecordSetResult(new MissionKeys().getMissionInfo());
                return new ServiceResult(false, INVALID_PARAM);
            }
            return new ServiceResult(false, INTERNAL_ERROR);
        }
    public Object viewMyCompletedMissionChains(Object[] params)
    {
        return new ServiceResult();
    }
    public Object viewTopRatedMissionChains(Object[] params)
    {
        return new ServiceResult();
    }
    public Object viewFeaturedMissionChains(Object[] params)
    {
        return new ServiceResult();
    }
    public Object viewMostPlayedMissionChains(Object[] params)
    {
        return new ServiceResult();
    }
    public Object viewMostRecentMissionChains(Object[] params)
    {
        return new ServiceResult();
    }
    public Object viewSearchMissionChains(Object[] params)
    {
        return new ServiceResult();
    }

    public Object addMissionKey(Object[] params)
    {
        if (!dsUtils.invalidSession()) return new ServiceResult(false, SESSION_EXPIRED);
        if( params != null )
        {
            if (params.length == 5)
            {
                String visible = (Objects.equals(String.valueOf(params[3]), "true")) ? "Y" : "N";
                return AvatarsDaoImpl.addMissionKey(String.valueOf(params[1]), String.valueOf(params[2]), String.valueOf(params[4]), visible, dsUtils.aid());
            }
            return new ServiceResult(false, INVALID_PARAM);
        }
        return new ServiceResult(false, INTERNAL_ERROR);
    }

    // GAME WIDGETS

    public Object getGameTournament(Object[] params)
    {
        //if (!dsUtils.invalidSession()) return new ServiceResult(false, SESSION_EXPIRED);
        return new ServiceResult();
    }

    @Override
    public void updateBalance(Object[] params)
    {
        log.info("updateBalance - params {}", new Object[]{params});
        Date now = new Date();
        Object userId = params[0];
        Object cp = params[1];
        String sessionId = String.valueOf(params[2]);
        String avatarId = String.valueOf(params[3]);
//        if (cp.equals(false))
        Object[] goldUpdate = new Object[]{notificationMessage(null, "balanceUpdate", false, now, "hidden")};
        Object[] cpUpdate = new Object[]{notificationMessage(null, "cpUpdate", false, now, "hidden")};

        System.out.println("updateBalance - params " + params);

        SwmsCore.globalScope.getClientConnections().stream().filter(c -> c.getClient().getAttribute("avatarId").equals(avatarId)).forEach(
                // get connection of c
                c ->
                {
                    ISharedObject avatarSO = getSharedObject(c.getScope(), "Avatars");
                    ISharedObject aviSO = getSharedObject(c.getScope(), "Avatar." + avatarId);

                    if (cp.equals(true))
                    {
                        avatarSO.sendMessage("onChat", List.of(cpUpdate));
                        avatarSO.sendMessage("onChat", List.of(goldUpdate));
                    }
                    else
                    {
                        avatarSO.sendMessage("onChat", List.of(goldUpdate));
                        aviSO.setDirty("gold");
                        avatarSO.setDirty(avatarId);
                    }
                }
        );

    }

    public void rewardMission(Object[] params)
    {
        log.info("rewardMission - params {}", new Object[]{params});
        String avatarId = String.valueOf(params[0]);
        Object xp = params[1];
        Object xpLevelType = params[2];
//        Object isCapped = params[3];

        AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
        UInteger primaryXP = avatarsDao.getXPLevel(avatarId, 8);
        AtomicInteger level = new AtomicInteger();
        AtomicInteger primaryLevel = new AtomicInteger();
        AtomicReference<ArrayList<ObjectMap<Object, Object>>> xpLevels = new AtomicReference<>(new ArrayList<>());
        Date now = new Date();
        Object[] goldUpdate = new Object[]{notificationMessage(null, "balanceUpdate", false, now, "hidden")};
        String path = "";

        switch (Integer.parseInt(String.valueOf(Math.round(Double.parseDouble(String.valueOf(xpLevelType))))))
        {
            case 1 -> path = "Artist";
            case 2 -> path = "Explorer";
            case 3 -> path = "Gamer";
            case 4 -> path = "Social";
            case 5 -> path = "Arena";
            case 6 -> path = "Farming";
            case 7 -> path = "Crafting";
        }

        String finalPath = path;
        SwmsCore.globalScope.getClientConnections().stream().filter(c -> c.getClient().getAttribute("avatarId").equals(avatarId)).forEach(
                // get connection of c
                c -> {
                    // get connection of aid
                    ISharedObject avatarSO = getSharedObject(c.getScope(), "Avatars");
                    ISharedObject aviSO = getSharedObject(c.getScope(), "Avatar." + avatarId);
                    avatarSO.acquire();
                    aviSO.acquire();

                    // xp is capped
                    if (Objects.equals(xp, false)) {
                        avatarSO.sendMessage("onChat", List.of(goldUpdate)); // mission still rewards gold/tokens
                        avatarSO.sendMessage("onChat",
                        List.of(notificationMessage(null, "You’ve earned the max amount of XP for " + finalPath +". You can earn more tomorrow!", false, now, "warn")));

                        setAvatarXPLevel(avatarId, xpLevels, avatarsDao, avatarSO, aviSO);
                        return;
                    }
                    else
                        avatarSO.sendMessage("onChat", List.of(goldUpdate));

                    int xpLevelTypeInt = Integer.parseInt(String.valueOf(Math.round(Double.parseDouble(String.valueOf(xpLevelType)))));
                    int xpInt = Integer.parseInt(String.valueOf(Math.round(Double.parseDouble(String.valueOf(xp)))));
                    UInteger xpLevel = avatarsDao.getXPLevel(avatarId, xpLevelTypeInt);

                    // figure out level then update level
                    level.set(Avatars.levelUpLevels(xpLevel, xpLevelTypeInt, xpInt) + avatarsDao.getXPLevel(avatarId, xpLevelTypeInt).intValue());

                    avatarsDao.updateXPLevel(avatarId, level.get(), xpLevelTypeInt);

                    primaryLevel.set(Avatars.levelUpLevels(primaryXP, 8, avatarsDao.getPrimaryXP(avatarId)) + avatarsDao.getXPLevel(avatarId, 8).intValue());
                    avatarsDao.updateXPLevel(avatarId, primaryLevel.get(), 8);

                    // update xp
                    xpLevels.set(avatarsDao.setXP(avatarId));
                    avatarSO.setDirty(avatarId);
                    aviSO.removeAttribute("xpLevels");
                    aviSO.setDirty("xpLevels");
                    aviSO.setAttribute("xpLevels", xpLevels.get());
                    aviSO.setDirty("xpLevels");

                    aviSO.release();
                    avatarSO.release();

                });

    }

    public void updateSpaceSale(Object[] params)
    {
       String spaceId = String.valueOf(params[0]);
       String saleType = String.valueOf(params[1]);
       String currency = String.valueOf(params[2]);
       Double price = Double.parseDouble(String.valueOf(params[3]));
       Double priceTokens = Double.parseDouble(String.valueOf(params[4]));
         String avatarId = String.valueOf(params[5]);
        SwmsCore.globalScope.getClientConnections().stream().filter(c -> c.getScope().getName().equals(spaceId)).forEach(
                // get connection of c
                c -> {
                    // get connection of aid
                    ISharedObject spaceSO = getSharedObject(c.getScope(), "Space");
                    spaceSO.acquire();
                    spaceSO.beginUpdate();
                    spaceSO.setAttribute("forSale", saleType);
                    if (currency.equals("gold"))
                        spaceSO.setAttribute("price", price);
                    else
                        spaceSO.setAttribute("priceTokens", priceTokens);
                    spaceSO.endUpdate();
                    spaceSO.release();

                }
        );
    }

    public void refreshSpace(Object[] params)
    {
        log.info("refreshSpace - params {}", new Object[]{params});
        String spaceId = String.valueOf(params[0]);
        String saleType = String.valueOf(params[1]);
        Double price = Double.valueOf(String.valueOf(params[2]));
        String priceTokens = String.valueOf(params[3]);
        SwmsCore.globalScope.getClientConnections().stream().filter(c -> c.getScope().getName().equals(spaceId)).forEach(
                // get connection of c
                c -> {
                    // get connection of aid
                    ISharedObject spaceSO = getSharedObject(c.getScope(), "Space");
                    spaceSO.acquire();
                    spaceSO.beginUpdate();
                    spaceSO.setAttribute("forSale", saleType);
                    spaceSO.setAttribute("price", price);
                    spaceSO.endUpdate();
                    spaceSO.release();

                    //send a refresh to all avatars in the space
//                    ISharedObject avatarSO = getSharedObject(c.getScope(), "Avatars");
//                    avatarSO.acquire();
////                    c.invoke("stop", new Object[]{"spaceTerminating", "Space Rebooting!"});
//                    avatarSO.sendMessage("stop", List.of("spaceTerminating", "Space Rebooting!"));
//                    avatarSO.release();
                    Set<IConnection> connections = SwmsCore.roomScope.getClientConnections();
                    for (IConnection connection : connections) {
//                        if (connection.isConnected()) {
//                            invokeOnAllConnections("stop", new Object[]{"spaceTerminating", "Space Rebooting!"});
//                            invokeOnConnection(connection,"stop", new Object[]{"spaceTerminating", "Space Rebooting!"});
//                        invokeOnClient(SwmsCore.iConnection.getClient(), SwmsCore.globalScope, "stop", new Object[]{"spaceTerminating", "Space Rebooting!"});

//                        }
                    }
                    log.info("refreshSpace - connections {}", new Object[]{SwmsCore.globalScope.getClientConnections()});
                    if (c instanceof IServiceCapableConnection invokeConn)
                        invokeConn.invoke("stop", new Object[]{"spaceTerminating", "Space Rebooting!"});
                    invokeOnAllConnections( SwmsCore.roomScope,"stop", new Object[]{"spaceTerminating", "Space Rebooting!"});

                }
        );
    }

    // SMI call when editing avatar XP to show in-game in real-time
    public void editXPLevel(Object[] params)
    {
        log.info("editXPLevel - params {}", new Object[]{params});
        String avatarId = String.valueOf(params[0]);
        AtomicReference<ArrayList<ObjectMap<Object, Object>>> xpLevels = new AtomicReference<>(new ArrayList<>());
        AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
        SwmsCore.globalScope.getClientConnections().stream().filter(c -> c.getClient().getAttribute("avatarId").equals(avatarId)).forEach(
                // get connection of c
                c -> {
                    ISharedObject avatarSO = getSharedObject(c.getScope(), "Avatars");
                    ISharedObject aviSO = getSharedObject(c.getScope(), "Avatar." + avatarId);
                    avatarSO.acquire();
                    aviSO.acquire();
                    setAvatarXPLevel(avatarId, xpLevels, avatarsDao, avatarSO, aviSO);
                });

    }

    private void setAvatarXPLevel(String avatarId, AtomicReference<ArrayList<ObjectMap<Object, Object>>> xpLevels, AvatarsDaoImpl avatarsDao, ISharedObject avatarSO, ISharedObject aviSO) {
        xpLevels.set(avatarsDao.setXP(avatarId));
        avatarSO.setDirty(avatarId);
        aviSO.setAttribute("xpLevels", null);
        aviSO.setDirty("xpLevels");
        aviSO.setAttribute("xpLevels", xpLevels.get());
        aviSO.setDirty("xpLevels");
        aviSO.release();
        avatarSO.release();
    }
    public Object getCurrentApp(Object[] params)
    {
        return new ServiceResult();
    }
    public void removeItemFromSpace(Object[] params)
    {
        String avatarId = String.valueOf(params[0]);
        String itemId = String.valueOf(params[1]);
        ItemsDaoImpl idi = new ItemsDaoImpl();
        SwmsCore.globalScope.getClientConnections().stream().filter(c -> c.getClient().getAttribute("avatarId").equals(avatarId)).forEach(
                // get connection of c
                c -> {
                    ISharedObject items = getSharedObject(c.getScope(), "Items");
                    if (idi.isForSale(itemId))
                        SwmsCore.updateItemSale(new Object[]{123, itemId, "N", NULL, -1});

                    items.removeAttribute(itemId);
                    items.setDirty(itemId);
                    ISharedObject item = getSharedObject(c.getScope(), "Item." + itemId);
                    if (item != null) {
                        if (!item.isAcquired())
                            item.acquire();
                        item.removeSharedObjectListener(new itemListener(itemId));
                        item.clear();
//			item.close();
//			if (item.isAcquired())
//				item.release();
//			item.release();

//			item.close();
//			destroySharedObject("Item."+itemId);
                        idi.removeItem(itemId);

                    }
                });

    }
}
