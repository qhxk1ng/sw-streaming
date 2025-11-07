package com.smallworlds;

import com.smallworlds.daoimpl.*;
import com.smallworlds.entities.Items;
import com.smallworlds.entities.Spaces;
import com.smallworlds.entities.User;
import com.smallworlds.entities.avatar.Avatars;
import com.smallworlds.entity.item.external.amf.result.ItemChangedResult;
import com.smallworlds.entity.space.result.ClientIdResult;
import com.smallworlds.listeners.*;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.StringResult;
import com.smallworlds.service.result.space.LockResult;
import com.smallworlds.service.user.result.UserCPSettingsResult;
import com.smallworlds.util.ConnectionConfiguration;
import com.smallworlds.websocket.WebSocketChatDataListener;
import org.red5.io.utils.ObjectMap;
import org.red5.net.websocket.WebSocketConnection;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IClient;
import org.red5.server.api.IClientRegistry;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.service.IServiceCapableConnection;
import org.red5.server.api.so.ISharedObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

import static com.smallworlds.db.api.Tables.AVATARS;
import static com.smallworlds.db.api.Tables.AVATAR_ITEMS;
import static com.smallworlds.permissions.UserPermissions.*;
import static com.smallworlds.service.errors.ErrorCodes.*;
import static com.smallworlds.websocket.WebSocketMethods.handleOnlineUsers;
import static com.smallworlds.websocket.WebSocketMethods.handleSpaceName;
import static java.sql.JDBCType.NULL;
import static org.red5.server.api.service.ServiceUtils.invokeOnAllConnections;
import static org.red5.server.api.service.ServiceUtils.invokeOnConnection;

public class SwmsCore extends MultiThreadedApplicationAdapter {

	private static final Logger log = LoggerFactory.getLogger(SwmsCore.class);
	//	private IPendingServiceCall call;
	public static IScope appScope;
	public static IScope roomScope;
	public static int userId = 0;
	public static String avatarId = "";
	public static String sessionId = "";
	private boolean seenRoomStart = false;
	public String serverIP = "";
	public String SWSID = "";
	//	Map<String, Object> avatararray = new HashMap<String, Object>();
//	Hashtable<String, Object> avatararray = new Hashtable<String, Object>();
//	public String clientId;

	ISharedObject init = null;
	ISharedObject space = null;
	//	ISharedObject currentSpace = null;
	ISharedObject avatars = null;
	ISharedObject avatarController = null;
	ISharedObject items = null;
	ISharedObject trade = null;
	ISharedObject itemsController = null;
	ISharedObject spaceWindowConfig = null;
	ISharedObject avatar = null;
	//	RemotingClient rtmpClient;
	public static IConnection iConnection;
//	private final ISharedObject chatRoom = null;
//	private IContext context;
//	private static final int BOOT_TIME = 300000;
//	private final long activatedAt = Long.MAX_VALUE;

	//	private static ServletContext servletContext;
	public static IClientRegistry clientRegistry;
	public static IScope globalScope;



	@Override
	public boolean appStart(IScope app) {
		this.appScope = app;
		System.setProperty("org.jooq.no-tips", "true");
//		context = app.getContext();
		log.info("Application start {}", app);
		/* Add connection listener */
		// register client registry
//		IClientRegistry clientR;
		globalScope = app;
//		clientRegistry = context.getClientRegistry();
		// new client connection
//		app.connect(Red5.getConnectionLocal());
//		IClient client = Red5.getConnectionLocal().getClient();
//		clientId = Red5.getConnectionLocal().getClient().getId();
//		log.info("Client ID: {}", clientId);


		UserDaoImpl userDao = new UserDaoImpl();
		userDao.clearOnlineUsers();
//		app.registerServiceHandler("ds", handler);
//		server.addListener(connectionListener);
		return super.appStart(app);
	}

	@Override
	public void appStop(IScope arg0) {

		log.info("Application stop {}", arg0);

		super.appStop(arg0);
	}

	@Override
	public boolean connect(IConnection conn, IScope scope, Object[] params) {
		log.info("Connect {}",Arrays.toString(params));
		iConnection = conn;

		getTotalConnections(appScope);
		// pass app to objectEncoding as params

		log.info("Client connect {}", conn.getConnectParams());

		return super.connect(conn, scope, params);
	}

	@Override
	public boolean appConnect(IConnection conn, Object[] params) {
		log.info("Client connect {}", conn);
		iConnection = conn;
		getTotalConnections(appScope);


		return super.appConnect(conn, params);
	}

	@Override
	public void appDisconnect(IConnection conn) {
		log.info("Client disconnect {}", conn);

		getTotalConnections(appScope);

		/* Comment out the above call and uncomment the method call below to see alternate way of reading attributes */
		// readAttributes2(conn);

		super.appDisconnect(conn);
	}


	private ISharedObject initSharedObject(IScope scope, String name, boolean persistent) throws Exception {

		ISharedObject so;

		createSharedObject(scope, name, persistent);
		so = this.getSharedObject(scope, name, persistent);
		if (so == null) throw new Exception("SharedObject was not created");

		if (!so.isAcquired())
			so.acquire();


		return so;
	}

	@Override
	public boolean roomStart(IScope room) {
		log.info("roomStart {} ", room);
		roomScope = room;
		try {
			init = initSharedObject(roomScope, "init", true);

			init.setAttribute("complete", true);
			init.setDirty("complete");
			init.addSharedObjectListener(new initListener());
//			items.close();
			space = initSharedObject(roomScope, "Space", true);
			space.addSharedObjectListener(new initListener());


			SpacesDaoImpl sdi = new SpacesDaoImpl();
			Spaces spaceSelect = SpacesDaoImpl.selectById(Integer.parseInt(roomScope.getName()));
			int modelId = spaceSelect.getModelId();

			Spaces modelSelect = sdi.selectModelById(modelId);
//			if (!space.hasAttribute("complete"))
//			{
			space.beginUpdate();
			space.setAttribute("complete", true);
			// Space.as
			space.setAttribute("name", spaceSelect.getName());
			space.setAttribute("details", spaceSelect.getDesc());
			space.setAttribute("access", spaceSelect.getAccessControl());
			space.setAttribute("config", spaceSelect.getConfig());
			space.setAttribute("ownerId", String.valueOf(spaceSelect.getOwner_id()));
			space.setAttribute("joinChannel", "1");
			space.setAttribute("instanceable", spaceSelect.isInstanceable());
			space.setAttribute("maxVisitors", spaceSelect.getMaxVisitors());
			space.setAttribute("model", modelSelect.getModel_source());
			space.setAttribute("alias", spaceSelect.getAlias());

			// Purchasable Entity.as
			space.setAttribute("forSale", spaceSelect.getForSale());
			space.setAttribute("price", Double.valueOf(String.valueOf(spaceSelect.getSalePriceGold())));
			space.setAttribute("priceTokens", spaceSelect.getSalePriceTokens());
			space.setAttribute("lastPurchasedAmount", null);
			space.setAttribute("lastPurchasedTokens", null);

//				space.setAttribute("isFavorite", spaceSelect.getShowInPlacesPanel());
//				space.setAttribute("refreshRole", true);
			space.endUpdate();

			space.addSharedObjectListener(new initListener());

			seenRoomStart = true;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return super.roomStart(room);
	}

	@Override
	public void roomStop(IScope room) {
//		destroySharedObject("init");
//		destroySharedObject("space");
//		destroySharedObject("Space."+roomScope.getName()+".WindowWidgetConfig");
		log.info("roomStop {} ", room);
		getTotalConnections(appScope);

		try {
			this.seenRoomStart = false;
			init = getSharedObject(room, "init");
			space = getSharedObject(room, "Space");
			items = getSharedObject(room, "Items");
			itemsController = getSharedObject(room, "Items.Controller");

			destroySharedObject("Avatars");

		} catch (Exception e) {
			e.printStackTrace();
		}

//		items.clear();


		spaceWindowConfig = getSharedObject(room, "Space." + room.getName() + ".WindowWidgetConfig");
		avatars = getSharedObject(room, "Avatars");
		avatarController = getSharedObject(room, "Avatars.Controller");

		if (avatars != null)
			avatars.close();
		if (avatarController != null)
			avatarController.close();

		super.roomStop(room);
	}

	@Override
	public boolean roomJoin(IClient client, IScope room) {
		roomScope = room;

        log.info("roomJoin({},{})", client.toString(), room.toString());
		getTotalConnections(appScope);

		WebSocketConnection wsconnections;
		wsconnections = WebSocketChatDataListener.getConnection("default");
		if (wsconnections != null) {
			handleOnlineUsers(wsconnections);
		}

		return super.roomJoin(client, room);

	}

	@Override
	public boolean roomConnect(IConnection conn, Object[] params) {

		log.info("roomConnect {} {} ", conn, params);
		IScope roomScope = conn.getScope();
		iConnection = conn;
		IScope currRoom = conn.getScope();
		log.info("Remoting Client {}", conn.getClient().getId());
		try {
//			roomScope.getContext().getClientRegistry().
			roomScope.getClientConnections().add(conn);
			SWSID = String.valueOf(params[0]);
//			this.clientId = String.valueOf(params[2]);

			UserDaoImpl udi = new UserDaoImpl();

			User swsid = udi.selectBySWSID(SWSID);

			userId = swsid.getId();
			User user = udi.getSWSID(userId);
			avatarId = udi.getChoosenAvatar(userId);

			TimeZone.setDefault(TimeZone.getTimeZone("America/Chicago"));
			if (user.getExpires().before(new Date())) {
//				if (conn instanceof IServiceCapableConnection invokeConn)
//					invokeConn.invoke("stop", new Object[]{"systemTerminating", "Your session has expired. Please log in again."});
				invokeOnConnection("stop", new Object[]{"systemTerminating", "Your session has expired. Please log in again."});
//				roomDisconnect(conn);
				return super.roomConnect(conn, params);
			} else if (!Objects.equals(user.getSWSID(), SWSID)) {
				// log out of game immediately
//				roomDisconnect(conn);
				return super.roomConnect(conn, params);
			}


//			conn.getScope().addEventListener(new avatarEventListener());

			conn.getClient().setAttribute("userId", userId);
			conn.setAttribute("userId", userId);
			conn.getClient().setAttribute("avatarId", avatarId);
			conn.setAttribute("avatarId", avatarId);
			conn.getClient().setAttribute("sessionId", SWSID);
			conn.setAttribute("sessionId", SWSID);

			//TODO SPACE ROLES
			SpacesDaoImpl sdi = new SpacesDaoImpl();
			Spaces spaceSelect = SpacesDaoImpl.selectById(Integer.parseInt(currRoom.getName()));
			String accessControl = spaceSelect.getAccessControl();
			AvatarsDaoImpl avatardb = new AvatarsDaoImpl();
			//check if banned for 5 minutes or indefinitely

			if (!Objects.equals(accessControl, "O")) {
				boolean access = false;
				boolean vip = false;
				boolean owner = spaceSelect.getOwner_id() == userId;
				if (owner)
					access = true;

				ObjectMap<String, Boolean> permissions = avatardb.getUserPermissions(userId);
				for (Map.Entry<String, Boolean> entry : permissions.entrySet()) {
					if (entry.getKey().contains(SPACE_ACCESS_ANY)) {
						access = true;
//						break;
					}
					if (entry.getKey().contains(GUI_HAS_VIP_PERMISSIONS)) {
						vip = true;
//						break;
					}
				}
				// O = open space, P = password, C = Owner only, V = VIP, M = Member only, R = registered only
				switch (accessControl) {
					case "M" -> {
						if (!access) {
							invokeOnConnection("stop", new Object[]{"spaceTerminating", "You are not allowed to enter this space."});
							return false;
						}
					}
					case "V" -> {
						if (!vip) {
							invokeOnConnection("stop", new Object[]{"spaceTerminating", "You are not allowed to enter this space."});
							return false;
						}
					}
				}
			}

//			AvatarsDaoImpl avatardb = new AvatarsDaoImpl();
//			avatardb.getAvatarsFromID(roomScope, Integer.parseInt(String.valueOf(conn.getClient().getAttribute("UserId"))));
			User ip = udi.getServerIP(currRoom, userId);
			serverIP = ip.getServerIP();
			udi.updateOnlineStatus(currRoom, avatarId, !Objects.equals(serverIP, ConnectionConfiguration.SERVERIP));

			if (sdi.isBanned(avatarId, Integer.parseInt(currRoom.getName()))) {
				return super.roomConnect(conn, params);
			}


			spaceWindowConfig = initSharedObject(roomScope, "Space." + roomScope.getName() + ".WindowWidgetConfig", true);

			spaceWindowConfig.addSharedObjectListener(new spaceWindowConfigListener());
			if (spaceSelect.getWindow_widget_config() == null)
				spaceWindowConfig.setAttribute("config", "<cycles><cycle scene_id='0' scene_time='1' scenery_id='1'/><cycle scene_id='0' scene_time='1' scenery_id='1'/><cycle scene_id='0' scene_time='1' scenery_id='1'/><cycle scene_id='0' scene_time='1' scenery_id='1'/><cycle scene_id='0' scene_time='1' scenery_id='1'/></cycles>");
			else
				spaceWindowConfig.setAttribute("config", spaceSelect.getWindow_widget_config());
			spaceWindowConfig.setDirty("config");
			items = initSharedObject(roomScope, "Items", true);
			items.addSharedObjectListener(new itemsListener());
			itemsController = initSharedObject(roomScope, "Items.Controller", false);
//			avatarController.addSharedObjectListener(new avatarControllerListener());
			itemsController.addSharedObjectListener(new itemController());
			if (getSharedObject(roomScope, "Avatars.Controller") == null)
				avatarController = initSharedObject(roomScope, "Avatars.Controller", false);
			else
				avatarController = getSharedObject(roomScope, "Avatars.Controller");
			if (getSharedObject(roomScope, "Avatars") == null)
				avatars = initSharedObject(roomScope, "Avatars", false);
			else
				avatars = getSharedObject(roomScope, "Avatars");
//			avatars.addSharedObjectListener(new initListener());
//			avatarController = initSharedObject(roomScope, "Avatars.Controller", false);
//			avatarController.addSharedObjectListener(new avatarControllerListener());
//
//			avatardb.getAvatarsFromID(roomScope, avatarId, userId);

			ItemsDaoImpl idi = new ItemsDaoImpl();
			idi.getItemsFromSpace(roomScope, roomScope.getName(), seenRoomStart);

			// foreach avatar in space get avatar from Avatars shared object
//			avatars = getSharedObject(conn.getScope(), "Avatars");
			avatardb.getAvatarsFromID(roomScope, avatarId, userId);

			if (avatars != null) {
				// foreach attribute in avatars shared object
				for (String key : avatars.getAttributeNames()) {
					// if attribute is an avatar
//					if (avatardb.isAvatar(key)) {
						// get uid for avatarId
						int userId = Integer.parseInt(String.valueOf(AvatarsDaoImpl.getAvatarByIdUint(key, AVATARS.OWNER_ID)));
                        log.info("getting avatar for userId: {}", userId);
						avatardb.getAvatarsFromID(roomScope, key, userId);
//					}
				}
			}

			String petId = avatardb.getAvatarPetId(userId);
			if (!Objects.equals(petId, "")) {
				PetsDaoImpl petsdb = new PetsDaoImpl();
				petsdb.setSharedPet(roomScope, petId, userId, avatarId);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return super.roomConnect(conn, params);
	}

	@Override
	public void roomDisconnect(IConnection conn) {

		log.info("Client disconnect from room {}", conn);
		getTotalConnections(conn.getScope());
		WebSocketConnection wsconnections;
		wsconnections = WebSocketChatDataListener.getConnection("default");
		if (wsconnections != null) {
			handleOnlineUsers(wsconnections);
		}
		roomScope = conn.getScope();
		this.seenRoomStart = false;
//		avatars = getSharedObject(room, "Avatars");
//		int uid = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		System.out.println("UserId: " + userId + " SessionId: " + sessionId);
		UserDaoImpl udi = new UserDaoImpl();
        AvatarsDaoImpl avatardb = new AvatarsDaoImpl();
		User user = udi.getSWSID(userId);

		if (!Objects.equals(user.getSWSID(), sessionId)) {
			super.roomDisconnect(null);
		}

		User ip = udi.getServerIP(roomScope, userId);
		serverIP = ip.getServerIP();
//		{
		//User is on live server
		udi.deleteOnlineStatus(conn.getScope(), String.valueOf(conn.getClient().getAttribute("avatarId")));
//		}
		avatars = getSharedObject(conn.getScope(), "Avatars");
		if (avatars != null) {
			if (avatars.getAttribute(String.valueOf(conn.getClient().getAttribute("avatarId"))) != null) {
				Set<IConnection> connections = conn.getScope().getClientConnections();
				for (IConnection connection : connections) {
					if (connection.isConnected()) {
						avatars.removeAttribute(String.valueOf(conn.getClient().getAttribute("petId")));
						avatars.removeAttribute(String.valueOf(conn.getClient().getAttribute("avatarId")));
						avatars.setDirty(String.valueOf(conn.getClient().getAttribute("avatarId")));
						avatars.setDirty(String.valueOf(conn.getClient().getAttribute("petId")));
					}
				}
			}
		}
//		ItemsDaoImpl itemsDao = new ItemsDaoImpl();
//		itemsDao.unRegisterListener(roomScope, Integer.parseInt(conn.getScope().getPath()));
//		space = getSharedObject(conn.getScope(), "Space");
//        String config = null;
//        try {
//            config = CompressionUtil.uncompress(space.getAttribute("config").toString());
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//        if (config.contains("allowLastKnownSpawn=\"false\""))
//           avatardb.clearPosition(String.valueOf(conn.getClient().getAttribute("avatarId")), conn.getScope().getName());

		avatar = getSharedObject(roomScope, "Avatar." + conn.getClient().getAttribute("avatarId"));
		ISharedObject petAvi = getSharedObject(roomScope, "Avatar." + conn.getClient().getAttribute("petId"));
//		if (avatar != null)
//			avatar.close();
		if (petAvi != null)
			petAvi.clear();
//			avatar.removeAttribute("actions");
//		conn.getClient().disconnect();
//		conn.close();
//		avatar.close();
//		items.close();
//		if (avatarController != null)
//			avatarController.close();
		super.roomDisconnect(conn);
	}

	public void destroySharedObject(String name) {

		ISharedObject so = getSharedObject(roomScope, name);

		if (so != null) {
//			so.removeSharedObjectListener(roomListener);
			if (so.isAcquired()) {
				so.release();
				so.close();
			}
		}

		so = null;
	}

	public static int getTotalConnections(IScope scope) {
		int total = 0;
		Set<IConnection> connections = scope.getClientConnections();
		for (IConnection connection : connections) {
			if (connection.isConnected()) {
				total++;
			}
		}
		log.info("Total connections currently in scope {} = {}", scope.getPath(), total);
		// send ws message to all connections in the scope

		return total;
	}


	/*
	 * BEGIN SW METHODS
	 */

	public Object removeItemFromSpace(Object[] params) {
		//TODO: PERMISSIONS (SPACE ROLES)
//		roomScope = Red5.getConnectionLocal().getScope();
		var timeconfig = params[0];
		log.info("removeItemFromSpace - params: {} ", new Object[]{params});
		String itemId = String.valueOf(params[1]);
		ObjectMap<Object, Object> result = new ObjectMap<>();
		ItemsDaoImpl idi = new ItemsDaoImpl();
		Items itemSelect = idi.getModelFromId(itemId);
		roomScope = Red5.getConnectionLocal().getScope();

		try {

			ISharedObject items = getSharedObject(roomScope, "Items");
		if (idi.isForSale(itemId))
			updateItemSale(new Object[]{timeconfig, itemId, "N", NULL, -1});

		if (idi.isNPC(itemId)) {
			System.out.println("NPC Dismiss");
			AvadroidDaoImpl npc = new AvadroidDaoImpl();

			npc.dismiss(roomScope, ItemsDaoImpl.getNPCAvatarId(itemId), itemId);
		}

		items.removeAttribute(itemId);
		items.setDirty(itemId);
		ISharedObject item = getSharedObject(roomScope, "Item." + itemId);
//		if (item != null) {
//			if (!item.isAcquired())
//				item.acquire();
//			item.close();

			item.removeSharedObjectListener(new itemListener(itemId));
			if (roomScope.hasAttribute(itemId))
				roomScope.removeAttribute(itemId);

//			item.release();

//			item.close();

//			result.put("item_id", itemSelect.getItem_id());
//			result.put("model_source", itemSelect.getModel_source());
//			result.put("success", true);

			idi.removeItem(itemId); //This updates the database..
			destroySharedObject("Item."+itemId);
			return new ItemChangedResult(itemSelect.getItem_id(), itemSelect.getModel_source());


		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//		log.info("Result - params: {} ", new Object[]{ result});

		return result;
	}
	public static byte BooleanToByte(boolean value) {
		if (value == true) {
			return 1;
		}
		return 0;
	}
	public ObjectMap<Object, Object> addItemToSpace(Object[] params) {
		//TODO: PERMISSIONS (SPACE ROLES)
		log.info("addItemToSpace - params: {} ", new Object[]{params});
		String timeconfig = String.valueOf(params[0]);
		String itemId = String.valueOf(params[1]);
		int spaceId = Integer.parseInt(String.valueOf(params[2]));
		ObjectMap<Object, Object> pos = (ObjectMap<Object, Object>) params[3];
		Double angle = Double.parseDouble(String.valueOf(params[4]));
		String bounds = String.valueOf(params[5]);
		Boolean gridActive = Boolean.valueOf(String.valueOf(params[6]));
		ObjectMap<Object, Object> result = new ObjectMap<>();
		roomScope = Red5.getConnectionLocal().getScope();
		Byte grid = BooleanToByte(gridActive);
		if (timeconfig == null || itemId == null || spaceId == 0 || pos == null || bounds == null) {
//			log.info("addItemToSpace - params: {} ", new Object[]{ "Missing params"});
			result.put("success", false);
			return result;
		}
		if (Integer.parseInt(roomScope.getName()) != spaceId) {
			result.put("success", false);
			return result;
		}

//		idi.getItemsFromSpace(this.roomScope, itemId, false);
		try {
			ItemsDaoImpl idi = new ItemsDaoImpl();
			idi.addItem(roomScope, spaceId, itemId, Double.valueOf(String.valueOf(pos.get("x"))), Double.valueOf(String.valueOf(pos.get("y"))), Double.valueOf(String.valueOf(pos.get("z"))), angle, bounds, grid);

//			ISharedObject item = initSharedObject(roomScope, "Item." + itemId, true);
			idi.getItemFromID(roomScope, itemId);
//			item.setDirty(true);

			Items itemSelect = idi.getModelFromId(itemId);
			ISharedObject items = getSharedObject(roomScope, "Items");
//			idi.getItemsFromID(roomScope, itemId);
			ObjectMap<Object, Object> itemmap = new ObjectMap<>();
			itemmap.put("uid", itemId);
			itemmap.put("cid", itemSelect.getItem_cid());
			items.setAttribute(itemId, itemmap);
			items.setDirty(itemId);


		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//		 getSharedObject(this.roomScope, );

//		item.acquire();
//	    item.notifyAll();
//	    item.setDirty(true);
		result.put("success", true);
		return result;

	}

	public ObjectMap<Object, Object> acquireAvatarLock(Object[] params) {
		//TODO: PERMISSIONS (SPACE ROLES)
		log.info("acquireAvatarLock - params: {} ", new Object[]{params});
		IConnection conn = Red5.getConnectionLocal();
//		if (params == null)
		String entity = String.valueOf(params[1]);
		ObjectMap<Object, Object> res = new ObjectMap<>();
		roomScope = Red5.getConnectionLocal().getScope();

		if (roomScope.getAttribute(entity) == null) {
			roomScope.setAttribute(entity, true);
//			conn.setAttribute("acquired_"+entity, entity);
//			conn.getAttributes().equals(roomScope.getAttributes().);

		} else if (roomScope.getAttribute(entity).equals(true)) {
			roomScope.setAttribute(entity, true);
			res.put("success", false);
			return res;
		}
//		ISharedObject avatar = getSharedObject(roomScope, "Avatar."+entity);
//		if (avatar != null)
//			avatar.acquire();
		ItemsDaoImpl idi = new ItemsDaoImpl();

		if (idi.isItem(entity)) {


			ISharedObject itemController = getSharedObject(roomScope, "Items.Controller");
			if (!itemController.isAcquired())
				itemController.acquire();

			ISharedObject items = getSharedObject(roomScope, "Items");
			if (!items.isAcquired())
				items.acquire();
			items.setDirty(entity);
		}

		res.put("acquired", true);
		res.put("name", entity);
		res.put("holderId", String.valueOf(conn.getClient().getAttribute("userId")));
		res.put("command", "lockSucceeded");
		res.put("success", true);

//		System.out.print(conn.getClient().getAttribute("UserId"));
		return res;

	}

	public Object releaseAvatarLock(Object[] params) {
		log.info("releaseAvatarLock - params: {} ", new Object[]{params});
		//TODO if it fails (other user tries to use same chair)
		ObjectMap<Object, Object> res = new ObjectMap<>();
		roomScope = Red5.getConnectionLocal().getScope();
		ItemsDaoImpl idi = new ItemsDaoImpl();

		Object entity = params[1];
		if (roomScope.getAttribute(String.valueOf(params[1])) != null)
		{
			roomScope.removeAttribute(String.valueOf(params[1]));
		}
		else if (roomScope.getAttribute(String.valueOf(params[1])) == null)
		{
			res.put("success", false);
			return new ServiceResult(false);
		}

		res.put("success", true);
		res.put("command", "releaseSucceeded");
		res.put("entity", params[1]);
		return new LockResult(res);

	}

	public ServiceResult acquireLock(Object[] params) {
		log.info("acquireLock - params: {} ", new Object[]{params});
		return new ServiceResult();
	}

	public LockResult releaseLock(Object[] params) {
		log.info("releaseLock - params: {} ", new Object[]{params});
		ObjectMap<Object, Object> res = new ObjectMap<>();
		res.put("acquired", true);
		res.put("name", params[1]);
		res.put("holderId", String.valueOf(params[2]));
		return new LockResult(res);
	}

	public ServiceResult registerClientPersistentFlag(Object[] params) {
		log.info("registerClientPersistentFlag - params: {} ", new Object[]{params});
		return new ServiceResult();
	}

	public ServiceResult removeClientPersistentProperty(Object[] params) {
		log.info("removeClientPersistentProperty - params: {} ", new Object[]{params});
		roomScope = Red5.getConnectionLocal().getScope();
		Object SharedObject = params[1];
		Object peristentProperty = params[2];
		Object property = params[3];
		try {
			ISharedObject so = getSharedObject(roomScope, String.valueOf(SharedObject));
			so.removeAttribute(property.toString());
			so.setDirty(property.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return new ServiceResult();
	}

	public static void SMIBoot(String uid, IScope roomScope, IConnection conn) {
		AvatarsDaoImpl avatarboot = new AvatarsDaoImpl();
		Avatars Aviboot = avatarboot.getAvatarInfo(uid);
		//get connection
//		IServiceCapableConnection invokeConn = (IServiceCapableConnection) Red5.getConnectionLocal();
//		Set<IConnection> connections = roomScope.getClientConnections();

//		for(IConnection connection : connections)
//		{
//			if(connection.isConnected()){
//				invokeConn.invoke("stop", new Object[]{"systemTerminating", "Server restarting!"});
//			}
//		Red5.setConnectionLocal(conn);
//		roomScope.disconnect(conn);
//		((IServiceCapableConnection) Red5.getConnectionLocal()).invoke("stop", new Object[]{"systemTerminating", "Server restarting!"});
//		Set<IConnection> connections = conn.getScope().getClientConnections();
//		for (IConnection connection : connections) {
//			if (connection.isConnected()) {
		//avatar is in the same room
		invokeOnAllConnections("boot", new Object[]{Aviboot.getAvatar_id(), Aviboot.getFirstName(), Aviboot.getLastName(), "Mod"});
//				invokeOnAllConnections("stop", new Object[]{"systemTerminating", "Server restarting!"});
//			}
//		}
//		conn.close();
//		roomScope.removeClient(conn);
//		invokeConn.close();
//		}
//		roomScope.getClientConnections().forEach(conn -> {
//			if (conn.getClient().getAttribute("UserId").equals( uid))
//			{
		//get shared object
//				ISharedObject avatars = getSharedObject(roomScope, "Avatars");

		//invoke method

//			}
//				});
//		if (Red5.getConnectionLocal().getClient().getAttribute("UserId").equals(uid))
//		{
		// get connection

//			ISharedObject avatars = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatars");
		System.out.println("SMIBoot - UserId: " + uid + " scope: " + roomScope.getName() + " conn: " + conn.getClient().getAttribute("userId"));
//		}
//		invokeOnAllConnections("boot", new Object[]{Aviboot.getAvatar_id(), Aviboot.getFirstName(), Aviboot.getLastName(), "Mod"});
		System.out.println("Booted: " + Aviboot.getFirstName() + " " + Aviboot.getLastName());
	}


	public ServiceResult updateMyAvatarById(Object[] params) {    // this function is complete
		log.info("updateMyAvatarById - params {}", params);
		String timeconfig = String.valueOf(params[0]);
		String aid = String.valueOf(params[1]);
		ObjectMap<Object, Object> result = new ObjectMap<>();
		// error checking
		roomScope = Red5.getConnectionLocal().getScope();
		avatars = getSharedObject(roomScope, "Avatars");
		avatar = getSharedObject(roomScope, "Avatar." + aid);

		if (params[0] == null || params[1] == null) {
			return new ServiceResult(false);
		}

		AvatarsDaoImpl avatardb = new AvatarsDaoImpl();
		avatardb.getSnapshotDatabyID(roomScope, aid);

		return new ServiceResult();
	}

	public ServiceResult updateItemSecurity(Object[] params) {
		//TODO: PERMISSIONS (SPACE ROLES)
//		log.info("updateItemSecurity - params {}", new Object[] {params});
		roomScope = Red5.getConnectionLocal().getScope();

		// 0 = timeconfig 1 = itemID 2 = WHO CAN USE? O is owner, C is contributer, M is member, A is anyone parameter(3)= MOVE PERMISSIONS same as paramter(2) parameter(4) = boolean?
		String timeconfig = String.valueOf(params[0]);
		String itemID = String.valueOf(params[1]);
		String use = String.valueOf(params[2]);
		String move = String.valueOf(params[3]);
		String edit = String.valueOf(params[4]);
		int uid = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		// error checking
		if (timeconfig == null || itemID == null) {
			return new ServiceResult(false);
		}
		if (use == null || move == null || edit == null) {
			return new ServiceResult(false);
		}
		if (sessionCheck(uid, sessionId)) return new ServiceResult(false, SESSION_EXPIRED);

		// Update item security
		ItemsDaoImpl itemDao = new ItemsDaoImpl();
		itemDao.updateItemsSecurity(roomScope, itemID, use, move, edit);
		return new ServiceResult();
	}

	public ServiceResult updateAvatarSpace(Object[] params) {
		//TODO: PERMISSIONS (SPACE ROLES)
		IScope currScope = Red5.getConnectionLocal().getScope();
//		roomScope = Red5.getConnectionLocal().getScope();
		log.info("updateAvatarSpace - params {}", new Object[]{params});

		var timeconfig = params[0];
		var id = params[1];
		var name = params[2];
		var description = params[3];
		var access = params[4];
		var config = params[5];
		var showInPlacesPanel = params[6]; //teleport?
		var joinChannel = params[7];
		var instanceable = params[8];
		var maxVisitors = params[9];
		var spaceGroupId = params[10];
		int userId = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));

//		int uid = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("UserId")));
//		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		if (timeconfig == null || id == null || name == null || description == null || access == null || config == null || showInPlacesPanel == null || joinChannel == null || instanceable == null || maxVisitors == null || spaceGroupId == null) {
			return new ServiceResult(false);
		}

		// check permissions
		if (userId == 0 || sessionId == null) {
			return new ServiceResult(false);
		}
		// check session with userId
		if (sessionCheck(userId, sessionId))
			return new ServiceResult(false, SESSION_EXPIRED, "Session expired");
		// send a msg to websocket to update the space
		// make sure websocket is connected on path "default"


		SpacesDaoImpl spaceDao = new SpacesDaoImpl();
		spaceDao.updateSpace(userId, sessionId, currScope, id, name, description, access, config, showInPlacesPanel, joinChannel, instanceable, maxVisitors, spaceGroupId);
		WebSocketConnection connections;
		connections = WebSocketChatDataListener.getConnection("default");
		if (connections != null) {
			handleSpaceName(null, connections, "/space/" + id);
		}
		return new ServiceResult();
	}

	public ServiceResult updateAvatarSpacePassword(Object[] params) {
		//TODO: PERMISSIONS (SPACE ROLES)
		IScope currScope = Red5.getConnectionLocal().getScope();
		var timeconfig = params[0];
		var spaceId = params[1];
		var password = params[2];
		// error checking
		if (timeconfig == null || spaceId == null || password == null)
			return new ServiceResult(false);
		if (sessionCheck(userId, sessionId))
			return new ServiceResult(false, SESSION_EXPIRED, "Session expired");
		SpacesDaoImpl spaceDao = new SpacesDaoImpl();
		spaceDao.updateSpacePassword(userId, sessionId, currScope, spaceId, BCrypt.hashpw(String.valueOf(password), BCrypt.gensalt()));
		return new ServiceResult();
	}

	public ServiceResult saveMember(Object[] params) {
		log.info("saveMember - params {}", new Object[]{params});
		roomScope = Red5.getConnectionLocal().getScope();
		userId = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		avatarId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("avatarId"));
		sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		if (sessionCheck(userId, sessionId))
			return new ServiceResult(false, SESSION_EXPIRED);
		if (params[0] == null || params[1] == null || params[2] == null || params[3] == null)
			return new ServiceResult(false, INVALID_PARAM);
		// define vars from parameters
		int spaceId = Integer.parseInt(String.valueOf(params[1]));
		String memberAvatarId = String.valueOf(params[2]);
		int roleId = Integer.parseInt(String.valueOf(params[3]));

		// check if officer or staff or owner
		AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
		boolean isStaff = false;
		boolean isOfficer = false;
		boolean isOwner = false;
		ObjectMap<String, Boolean> permissions = avatarsDao.getUserPermissions(userId);
		for (Map.Entry<String, Boolean> entry : permissions.entrySet()) {
			if (entry.getKey().contains(GUI_STAFF) || entry.getKey().contains(SPACE_ADMIN)) {
				isStaff = true;
				break;
			}
		}
		SpacesDaoImpl sdi = new SpacesDaoImpl();
		Spaces space = sdi.selectById(spaceId);
		if (space.getOwner_id() == userId)
			isOwner = true;
		if (SpacesDaoImpl.isOfficer(avatarId, spaceId))
			isOfficer = true;

		if (isStaff || isOwner || isOfficer)
			sdi.addMember(roomScope, memberAvatarId, spaceId, roleId);
		else
			return new ServiceResult(false, DO_NOT_HAVE_PERMISSION);
//		invokeOnClient(Red5.getConnectionLocal().getClient(), roomScope, "space.refreshRole", new Object[]{});
//		invokeOnConnection("space.refreshRole", new Object[]{});
		return new ServiceResult();
	}

	public ServiceResult removeMember(Object[] params) {
		log.info("removeMember - params {}", new Object[]{params});
		roomScope = Red5.getConnectionLocal().getScope();
		//TODO permissions
		int spaceId = Integer.parseInt(String.valueOf(params[1]));
		String memberAvatarId = String.valueOf(params[2]);
		SpacesDaoImpl sdi = new SpacesDaoImpl();
		// check if officer or staff or owner
		AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
		boolean isStaff = false;
		boolean isOfficer = false;
		boolean isOwner = false;
		ObjectMap<String, Boolean> permissions = avatarsDao.getUserPermissions(userId);
		for (Map.Entry<String, Boolean> entry : permissions.entrySet()) {
			if (entry.getKey().contains(GUI_STAFF) || entry.getKey().contains(SPACE_ADMIN)) {
				isStaff = true;
				break;
			}
		}
		Spaces space = sdi.selectById(spaceId);
		if (space.getOwner_id() == userId)
			isOwner = true;
		if (SpacesDaoImpl.isOfficer(avatarId, spaceId))
			isOfficer = true;

		if (isStaff || isOwner || isOfficer)
			sdi.removeMember(roomScope, memberAvatarId, spaceId);
		else
			return new ServiceResult(false, DO_NOT_HAVE_PERMISSION);
		return new ServiceResult();
	}

	public static ServiceResult updateItemSale(Object[] params) {
		//TODO: PERMISSIONS (SPACE ROLES)
		roomScope = Red5.getConnectionLocal().getScope();
		log.info("updateItemSale - params {}", new Object[]{params});
		var timeconfig = params[0];
		var itemID = params[1];
		var forSale = params[2];
		var currency = params[3];
		var price = params[4];
		int uid = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		if (sessionCheck(uid, sessionId)) return new ServiceResult(false, 2, "Session expired");

		if (timeconfig == null || itemID == null) {
			return new ServiceResult(false);
		}

		// Update item sale
		ItemsDaoImpl itemDao = new ItemsDaoImpl();
		itemDao.updateItemsSale(roomScope, itemID, forSale, currency, price);

		return new ServiceResult();
	}

	public ServiceResult instancePurchase(Object[] params) {
		log.info("instancePurchase - params {}", new Object[]{params});
		var timeConfig = params[0];
		var itemId = params[1];
		var type = params[2]; // if true, it is token buy. if false then it is a gold buy
		var avatarId = Red5.getConnectionLocal().getClient().getAttribute("avatarId");
		int uid = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		if (itemId == null || timeConfig == null || type == null) return new ServiceResult(false);
		if (sessionCheck(uid, sessionId)) return new ServiceResult(false, 2, "Session expired");
		// get item SO
		UserDaoImpl userDao = new UserDaoImpl();
		ItemsDaoImpl itemDao = new ItemsDaoImpl();
		Items item = itemDao.getModelFromId(String.valueOf(itemId));
		ISharedObject itemSO = getSharedObject(roomScope, "Item." + itemId);
		BigDecimal gold = item.getPrice();
		BigDecimal tokens = item.getPriceTokens();
		Object[] hiddenResult = new Object[]{HandlerChat.notificationMessage(avatarId, "balanceUpdate", false, new Date(), "hidden")};
		var soPrice = ((!Objects.equals(itemSO.getAttribute("price"), null))) ? Double.parseDouble(String.valueOf(itemSO.getAttribute("price"))) : 0;
		var soPriceTokens = (!Objects.equals(itemSO.getAttribute("priceTokens"), null)) ? Double.parseDouble(String.valueOf(itemSO.getAttribute("priceTokens"))) : 0;

		var ownerAID = itemSO.getAttribute("avatarId");
		if ( soPrice > 0 && Objects.equals(gold, BigDecimal.valueOf(soPrice))){
			// TODO give ownerAID gold
			userDao.updateUserGold(uid, gold);
			invokeOnConnection("onChat", hiddenResult);
			itemDao.purchaseItem(gold, avatarId, uid, itemId, "gold");
			itemSO.setAttribute("lastPurchasedAmount", gold);
			removeItem(itemId.toString());
		}
		else if (soPriceTokens > 0 && Objects.equals(tokens, BigDecimal.valueOf(soPriceTokens))){
			// item is priced for tokens
			userDao.updateUserTokens(uid, tokens);
			invokeOnConnection("onChat", hiddenResult);
			itemSO.setAttribute("lastPurchasedTokens", tokens);
			itemDao.purchaseItem(tokens, avatarId, uid, itemId, "tokens");
			removeItem(itemId.toString());
		}

		return new ServiceResult();
	}

	public ServiceResult purchaseItem(Object[] params) throws IOException, InterruptedException {
		roomScope = Red5.getConnectionLocal().getScope();
		int uid = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));

		//TODO MODEL BUY
		log.info("purchaseItem - params {}", new Object[]{params});
		var timeConfig = params[0];
		var currency = params[1]; // if true, it is token buy. if false then it is a gold buy
		var itemId = params[2];
		var config = params[3];
		var quantity = BigDecimal.valueOf((Double) params[4]);
		var base64Image = params[5];
		Date now = new Date();
		// Error checking
		if (timeConfig == null || currency == null || itemId == null) {
			return new ServiceResult(false);
		} else if (sessionCheck(uid, sessionId)) return new ServiceResult(false, 2, "Session expired");
		else {
			// Get item info
			ItemsDaoImpl itemDao = new ItemsDaoImpl();
			Items item = itemDao.getModelFromId(String.valueOf(itemId));
			ISharedObject avis = getSharedObject(roomScope, "Avatars");
			ISharedObject me = getSharedObject(roomScope, "Avatar." + avatarId);

			Object[] hiddenResult = new Object[]{HandlerChat.notificationMessage(avatarId, "balanceUpdate", false, now, "hidden")};
			BigDecimal gold = item.getModel_price_gold();
			BigDecimal tokens = BigDecimal.valueOf(item.getModel_price_tokens());
			quantity = quantity.setScale(0, RoundingMode.DOWN);

			UserDaoImpl userDao = new UserDaoImpl();

			if (Objects.equals(String.valueOf(currency), "true")) {
				// token buy
				userDao.updateUserTokens(uid, tokens.multiply(quantity));
				invokeOnConnection("onChat", hiddenResult);
				itemDao.purchaseModel(avatarId, uid, item.getModel_id(), config, tokens, quantity, base64Image, "T");
			} else {
				// gold buy
				userDao.updateUserGold(uid, gold.multiply(quantity));
				invokeOnConnection("onChat", hiddenResult);
				itemDao.purchaseModel(avatarId, uid, item.getModel_id(), config, tokens, quantity, base64Image, "G");
			}
		}
		// get item info for itemId
		return new ServiceResult();
	}


	public ServiceResult saveItemConfig(Object[] params) {
		//TODO: PERMISSIONS (SPACE ROLES)
		log.info("saveItemConfig - params {}", new Object[]{params});
		roomScope = Red5.getConnectionLocal().getScope();
		String itemID = String.valueOf(params[1]);
		String config = String.valueOf(params[2]);

		int uid = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		// error checking
		if (itemID == null || config == null) {
//			result.put("success", false);
			return new ServiceResult(false);
		}

		if (sessionCheck(uid, sessionId)) return new ServiceResult(false, 2, "Session expired");
		// update item's config
		ItemsDaoImpl updateItem = new ItemsDaoImpl();
		updateItem.updateItemsConfig(uid, sessionId, roomScope, itemID, config);
		return new ServiceResult();
	}

	public static boolean sessionCheck(int uid, String sessionId) {
		UserDaoImpl userDao = new UserDaoImpl();
		User user = userDao.getSWSID(uid);

		TimeZone.setDefault(TimeZone.getTimeZone("America/Chicago"));
		return !Objects.equals(user.getSWSID(), sessionId) || user.getExpires().before(new Date());
	}

	public Object saveMyCPSettings(Object[] params) {
		log.info("saveMyCPSettings - params {}", new Object[]{params});
		IConnection conn = Red5.getConnectionLocal();
		userId = Integer.parseInt(String.valueOf(conn.getClient().getAttribute("userId")));
		avatarId = String.valueOf(conn.getClient().getAttribute("avatarId"));
		String sessionId = String.valueOf(conn.getClient().getAttribute("sessionId"));
//		Object timeConfig = params[0];
		Object themeKey = params[1];
		Object overrideRankMinCL = params[2];
		ObjectMap<Object, Object> result = new ObjectMap<>();
		if (sessionCheck(userId, sessionId)) return new ServiceResult(false, 2);
		result.put("selectedThemeKey", themeKey);
		result.put("overrideRankMinCL", overrideRankMinCL);
		AvatarsDaoImpl avatarDB = new AvatarsDaoImpl();
		avatarDB.updateCPSettings(avatarId, themeKey, overrideRankMinCL);
		avatars = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatars");
		avatars.setDirty(String.valueOf(userId));
		avatar = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatar." + avatarId);
		avatar.beginUpdate();
		avatar.setAttribute("selectedCPThemeKey", themeKey);
		avatar.setAttribute("overrideCPRankMinCL", overrideRankMinCL);
		avatar.endUpdate();
		return new UserCPSettingsResult(result);
	}

	public ServiceResult resetCP(Object[] params) {
		log.info("resetCP - params {}", new Object[]{params});
		getConn();
		if (sessionCheck(userId, sessionId)) return new ServiceResult(false, 2);
		//TODO DEDUCT 1000 gold and reset bonus string and update attributes on avatar
		ISharedObject avatars = getSharedObject(roomScope, "Avatars");
		ISharedObject avatar = getSharedObject(roomScope, "Avatar." + avatarId);
		AvatarsDaoImpl avatarDB = new AvatarsDaoImpl();
		if (avatarDB.checkGold(userId, 1000) && !avatar.getAttribute("bonus").equals("")) {
			avatars.setDirty(String.valueOf(avatarId));
			avatarDB.resetCP(roomScope, avatarId);
		} else if (avatar.getAttribute("bonus").equals("")) return new ServiceResult(false, ACTION_INVALID_REQUEST);
		else return new ServiceResult(false, NOT_ENOUGH_CREDIT);
		return new ServiceResult();
	}

	public ServiceResult spendCP(Object[] params) {
		log.info("spendCP - params {}", new Object[]{params});
		getConn();
		ObjectMap<Object, Object> bonusString = (ObjectMap<Object, Object>) params[0]; // is a objectMap
//		DecimalFormat format = new DecimalFormat();
		// convert the value of bonusString to an int
		// Error Checking
		if (bonusString.isEmpty()) return new ServiceResult(false, INVALID_PARAM);
		if (sessionCheck(userId, sessionId)) return new ServiceResult(false, SESSION_EXPIRED);

		ISharedObject avatars = getSharedObject(roomScope, "Avatars");
		avatars.setDirty(String.valueOf(avatarId));
		AvatarsDaoImpl avatarDB = new AvatarsDaoImpl();
		avatarDB.updateBonusString(roomScope, avatarId, bonusString);
		return new ServiceResult();
	}

	private void getConn() {
		IConnection conn = Red5.getConnectionLocal();
		roomScope = conn.getScope();
		userId = Integer.parseInt(String.valueOf(conn.getClient().getAttribute("userId")));
		avatarId = String.valueOf(conn.getClient().getAttribute("avatarId"));
        sessionId = String.valueOf(conn.getClient().getAttribute("sessionId"));
    }

	public Object unwrapItem(Object[] params) {
		log.info("unwrapItem - params {}", new Object[]{params});
		Object timeconfig = params[0];
		Object itemId = params[1];
		ItemsDaoImpl item = new ItemsDaoImpl();
		IConnection conn = Red5.getConnectionLocal();
		roomScope = conn.getScope();
		avatarId = String.valueOf(conn.getClient().getAttribute("avatarId"));
		userId = Integer.parseInt(String.valueOf(conn.getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		ISharedObject itemSO = getSharedObject(roomScope, "Item." + itemId);
		if (sessionCheck(userId, sessionId)) return new ServiceResult(false, 2);
		if (itemSO == null) return new ServiceResult(false, 600);

		if (item.isInSpace(String.valueOf(itemId), avatarId)) {
			removeItem(String.valueOf(itemId));
			item.unwrapItem(String.valueOf(itemId), avatarId);
		}
		//get unwrap msg from itemId

		return new StringResult(String.valueOf(ItemsDaoImpl.AItemById(String.valueOf(itemId), AVATAR_ITEMS.GIFTMESSAGEUNWRAP)));
	}

	private void removeItem(String itemID) {
		IScope scope = Red5.getConnectionLocal().getScope();
		ISharedObject items = getSharedObject(scope, "Items");
		items.removeAttribute(itemID);
		items.setDirty(itemID);
		ISharedObject item = getSharedObject(scope, "Item." + itemID);
		if (item != null) {
			if (!item.isAcquired())
				item.acquire();
			item.clear();
//			item.close();

		}
		ItemsDaoImpl itemsDao = new ItemsDaoImpl();
		itemsDao.removeItem(itemID); //This updates the database..
	}

	//TODO?
	public ServiceResult saveCurrentSpace(Object[] params) {
		log.info("saveCurrentSpace - params {}", new Object[]{params});
		return new ServiceResult();
	}


	public ServiceResult updateMyAvatar(Object[] params) {
//		log.info("updateMyAvatar - params: {} ", new Object[]{params});
        // this call is used to update the avatar's attributes and the avatar's shared object
        roomScope = Red5.getConnectionLocal().getScope();



		IConnection conn = Red5.getConnectionLocal();
		avatarId = String.valueOf(conn.getClient().getAttribute("avatarId"));
//		userId = Integer.parseInt(String.valueOf(conn.getClient().getAttribute("userId")));
		SpacesDaoImpl sdi = new SpacesDaoImpl();
		if (sdi.isBanned(avatarId, Integer.parseInt(roomScope.getName())) && sdi.getBanTime(avatarId, Integer.parseInt(roomScope.getName())) != null && sdi.getBanTime(avatarId, Integer.parseInt(roomScope.getName())).isBefore(LocalDateTime.now()))
			sdi.removeTempBan(avatarId, Integer.parseInt(roomScope.getName()));
		if (sdi.isBanned(avatarId, Integer.parseInt(roomScope.getName())) && !sdi.hasExpires(avatarId, Integer.parseInt(roomScope.getName()))) {
			invokeOnConnection("ban", new Object[]{avatarId, SpacesDaoImpl.getSpaceBanReason(Integer.parseInt(roomScope.getName()), avatarId), "1", true});
//			roomDisconnect(conn);
//				return new ServiceResult(false, SPACE_BANNED);
		} else if (sdi.isBanned(avatarId, Integer.parseInt(roomScope.getName())) && sdi.hasExpires(avatarId, Integer.parseInt(roomScope.getName()))) {
			//format the date with 8:48 PM
			invokeOnConnection("ban", new Object[]{avatarId, "booted", "5 minutes", false});
//				return new ServiceResult(false, SPACE_BANNED);
		} else {

			// don't know what this did
			AvatarsDaoImpl avatardb = new AvatarsDaoImpl();
			 ISharedObject avi = getSharedObject(roomScope, "Avatar." + avatarId);
			avatars = getSharedObject(roomScope, "Avatars");
			// get avatarid from avatars
//			for (Object key : avatars.getAttributes().keySet()) {
//ObjectMap<Object, Object> avi = (ObjectMap<Object, Object>) avatars.getAttributes().get(key);
//				if (avi.get("uid").equals(avatarId)) {
//					avatarId = String.valueOf(key);
//					break;
//				}
//			}
			avatarController = getSharedObject(roomScope, "Avatars.Controller");
//				if (avi == null) {
//				avatars.setDirty(avatarId);
//				avatarController.sendMessage("waken", List.of(avatarId));

//				}
		}


		return new ServiceResult();
	}

	public ServiceResult updateMyPet(Object[] params) {
		log.info("updateMyPet - params: {} ", new Object[]{params});
//		AvatarsDaoImpl avatardb = new AvatarsDaoImpl();
//		avatardb.getAvatarsFromID(roomScope, userId);
		roomScope = Red5.getConnectionLocal().getScope();
		IConnection conn = Red5.getConnectionLocal();
		Object petId = null;
//		userId = Integer.parseInt(String.valueOf(conn.getClient().getAttribute("userId")));
		avatarId = String.valueOf(conn.getClient().getAttribute("avatarId"));
		avatars = getSharedObject(roomScope, "Avatars");
		// check uid and cid
		PetsDaoImpl petsdb = new PetsDaoImpl();
		for (Object key : avatars.getAttributes().keySet()) {
			ObjectMap<Object, Object> avatar = (ObjectMap<Object, Object>) avatars.getAttributes().get(key);
			if (avatar.get("cid").equals("ai.pet.PetAvatar")) {
				petId = avatar.get("uid");
//				petsdb.setSharedPet(roomScope, String.valueOf(petId), userId, avatarId);

			}
		}
		if (petsdb.isMyPet(avatarId, petId)) {
			conn.getClient().setAttribute("petId", petId);
			conn.setAttribute("petId", petId);
			petsdb.setSharedPet(roomScope, String.valueOf(petId), userId, avatarId);

		}

		return new ServiceResult();
	}

	public ServiceResult updateMyPetById(Object[] params) {
		log.info("updateMyPetById - params: {} ", new Object[]{params});
		Object petId = params[1];
		roomScope = Red5.getConnectionLocal().getScope();
		IConnection conn = Red5.getConnectionLocal();
		if (params.length > 0) {
			avatars = getSharedObject(roomScope, "Avatars");
			avatar = getSharedObject(roomScope, "Avatar." + petId);
			PetsDaoImpl petsdb = new PetsDaoImpl();
			petsdb.getPet(String.valueOf(petId));
			avatar.beginUpdate();
			avatar.setAttribute("headPostfix", petsdb.getPet(String.valueOf(petId)).getHeadPostfix());
			avatar.setAttribute("snapshotPostfix", petsdb.getPet(String.valueOf(petId)).getSnapshotPostfix());
			avatar.setAttribute("thumbPostfix", petsdb.getPet(String.valueOf(petId)).getHeadPostfix());
			avatar.setAttribute("name", petsdb.getPet(String.valueOf(petId)).getFirstName());
//			avatar.setAttribute("bio", petsdb.getPet(String.valueOf(petId)).get()); // TODO - add bio to entity avatar!
			avatar.setAttribute("config", petsdb.getPet(String.valueOf(petId)).getConfig());
			avatar.setAttribute("dirtySnapshot", true);
			avatar.endUpdate();
			avatars.setDirty(String.valueOf(petId));

		} else
			return new ServiceResult(false, 603);
		return new ServiceResult();
	}

	public ServiceResult saveAvatarDescription(Object[] params) {
		log.info("saveAvatarDescription - params: {} ", new Object[]{params});
		Object avatarId = params[1];
		Object name = params[2];
		Object lastName = params[3];
		Object description = params[4]; //motto/bio
		roomScope = Red5.getConnectionLocal().getScope();
		IConnection conn = Red5.getConnectionLocal();
		AvatarsDaoImpl avatardb = new AvatarsDaoImpl();
		PetsDaoImpl petsdb = new PetsDaoImpl();
		ISharedObject avatarSO = getSharedObject(roomScope, "Avatars");
		ISharedObject avatar = getSharedObject(roomScope, "Avatar." + avatarId);
		int uid = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		// error checking
		if (sessionCheck(uid, sessionId)) return new ServiceResult(false, 2, "Session expired");
		if (avatar == null)
			return new ServiceResult(false, 600);
		// TODO AI & Avatars?
		if (avatardb.isNPCAvatar(avatarId)) {
			avatardb.saveNPCAvatarDescription(avatarId, name, lastName, description);
			avatar.beginUpdate();
			avatar.setAttribute("firstName", name);
			avatar.setAttribute("name", name);
			avatar.setAttribute("lastName", lastName);
			avatar.setAttribute("bio", description);
			avatar.endUpdate();
			avatarSO.setDirty(String.valueOf(avatarId));
		} else if (petsdb.isPet(avatarId)) {
			petsdb.savePetDescription(avatarId, name, description);
			avatar.beginUpdate();
			avatar.setAttribute("name", name);
			avatar.setAttribute("bio", description);
			avatar.endUpdate();
			avatarSO.setDirty(String.valueOf(avatarId));
		} else
			return new ServiceResult(false);
		return new ServiceResult();
	}

	public ServiceResult joinTradeTable(Object[] params) {
		log.info("joinTradeTable - params: {} ", new Object[]{params});
		Object timeconfig = params[0];
		Object itemId = params[1];
		roomScope = Red5.getConnectionLocal().getScope();
		String avatarId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("avatarId"));
		String userId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId"));

		try {
			ISharedObject tradeSO = initSharedObject(roomScope, "Widget." + itemId + ".tradeWidgetSO", false);
//			tradeSO.addSharedObjectListener(new initListener());
			//random number for tradeId
			String tradeId = String.valueOf(Math.random() * 1000000);
			trade = initSharedObject(roomScope, "Widget." + itemId + ".trade_" + tradeId, false);
			trade.addSharedObjectListener(new initListener());
			if (tradeSO.getAttribute("avatar1Id") == null) {
				tradeSO.setAttribute("avatar1Id", avatarId);
				tradeSO.setAttribute("user1Id", userId);
				tradeSO.setAttribute("tradeId", tradeId);


			} else if (tradeSO.getAttribute("avatar2Id") == null) {
				tradeSO.setAttribute("avatar2Id", avatarId);
				tradeSO.setAttribute("user2Id", userId);
				tradeSO.setAttribute("tradeId", tradeId);

			} else {
				return new ServiceResult(false, 604);
			}
//			trade.setAttribute();

		} catch (Exception e) {
			log.error("Error creating TradeTable", e);
			return new ServiceResult(false, 600);
		}
		return new ServiceResult();
	}

	public ServiceResult registerClientPersistentProperty(Object[] params) throws Exception {
		log.info("registerClientPersistentProperty - params: {} ", new Object[]{params});
//		try {
//			roomScope = Red5.getConnectionLocal().getScope();
////			ObjectMap<Object, Object> amap = new ObjectMap<>();
//			avatars = getSharedObject(roomScope, String.valueOf(params[1]));
//		roomScope = Red5.getConnectionLocal().getScope();
		Object name = params[1];
		Object persistent = params[2];
		ISharedObject so = initSharedObject(roomScope, String.valueOf(name), Boolean.parseBoolean(String.valueOf(persistent)));
//		Object value = params[3];
//		so.getStringAttribute(String.valueOf(value));
		// register event listener on so
//		so.addSharedObjectListener(new initListener());


		return new ServiceResult();
	}

	public ClientIdResult getClientId(Object[] params) {
//		log.info("getClientId - params: {} ", new Object[]{ params});
		IConnection conn = Red5.getConnectionLocal();
		TimeZone.setDefault(TimeZone.getTimeZone("America/Chicago"));
		return new ClientIdResult(conn.getClient().getId(), new Date());
	}

	public ServiceResult bootAvatar(Object[] params) {    //COMPLETE
		log.info("bootAvatar - params: {} ", new Object[]{params});
		Object timeconfig = params[0];
		Object uid = params[1];
		Object ban = params[2]; // true = ban, false = 5 min ban
		//current avi
		String avatarId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("avatarId"));
		int userId = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));
		// error checking
		if (sessionCheck(userId, sessionId)) return new ServiceResult(false, SESSION_EXPIRED);
		if (timeconfig == null || uid == null || ban == null) return new ServiceResult(false, INVALID_PARAM);
		AvatarsDaoImpl booter = new AvatarsDaoImpl();
		AvatarsDaoImpl avatarboot = new AvatarsDaoImpl();
		Avatars booterAvi = booter.getAvatarInfo(avatarId);
		Avatars Aviboot = avatarboot.getAvatarInfo(String.valueOf(uid));

		boolean isStaff = false;
//		ArrayList<String> permissionCheck = new ArrayList<>();
//		permissionCheck.add(GUI_STAFF); permissionCheck.add(SPACE_ADMIN);
//		if (UserDaoImpl.checkPermissions(permissionCheck, Aviboot.getOwner_id()))
//			isStaff = true;

		AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
		ObjectMap<String, Boolean> permissions = avatarsDao.getUserPermissions(Aviboot.getOwner_id());
		for (Map.Entry<String, Boolean> entry : permissions.entrySet()) {
			if (entry.getKey().contains(GUI_STAFF) || entry.getKey().contains(SPACE_ADMIN)) {
				isStaff = true;
				break;
			}
		}
		// cannot ban a staff member, however they can be booted
		if (isStaff && ban.equals(true)) {
			return new ServiceResult(false, DO_NOT_HAVE_PERMISSION);
		}

		if (ban.equals(true)) // aid, reason, duration, permanent, channelId (null)
			invokeOnAllConnections("ban", new Object[]{Aviboot.getAvatar_id(), SpacesDaoImpl.getSpaceBanReason(Integer.parseInt(Red5.getConnectionLocal().getScope().getName()), String.valueOf(uid)), "0", ban});
		else {
			invokeOnAllConnections("boot", new Object[]{Aviboot.getAvatar_id(), Aviboot.getFirstName(), Aviboot.getLastName(), booterAvi.getFirstName() + " " + booterAvi.getLastName()});
			if (!isStaff)
				SpacesDaoImpl.temporaryBanAvatar(Integer.parseInt(Red5.getConnectionLocal().getScope().getName()), Aviboot.getAvatar_id());
		}
		return new ServiceResult();
	}

	public ServiceResult disconnectMe(Object[] params) {
		log.info("disconnectMe - params: {} ", new Object[]{params});

		return new ServiceResult();
	}

	public static IScope getScope(String sessionId) {
		return Red5.getConnectionLocal().getScope();

	}

	public void updateBalance(Object[] params) {
		Object cp = params[0];
		String aid = String.valueOf(params[1]);
		Date now = new Date();

//		IScope scope = connection.getScope();
		//get connection of aid
		globalScope.getClientConnections().stream().filter(c -> c.getClient().getAttribute("avatarId").equals(aid)).forEach(
				// get connection of c
				c -> {
					// get connection of aid
							ISharedObject avatarSO = getSharedObject(c.getScope(), "Avatars");
					IServiceCapableConnection invokeConn = (IServiceCapableConnection) c;

					if (cp.equals(true))
					{
						//invoke on connection
						invokeConn.invoke("updateBalance", new Object[]{cp, now});
					}
//						invokeOnConnection(c, "updateBalance", new Object[]{HandlerChat.notificationMessage(null, "cpUpdate", false, now, "hidden")});
					else
						invokeConn.invoke("updateBalance", new Object[]{HandlerChat.notificationMessage(null, "balanceUpdate", false, now, "hidden")});
//						invokeOnConnection(c, "updateBalance", new Object[]{HandlerChat.notificationMessage(null, "balanceUpdate", false, now, "hidden")});
				}
		);

		/*
		 * END SW METHODS
		 */

	}
}