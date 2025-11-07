package com.smallworlds;

import com.smallworlds.communication.chat.core.service.data.EmoteMessage;
import com.smallworlds.communication.chat.core.service.data.SayMessage;
import com.smallworlds.daoimpl.AvatarsDaoImpl;
import com.smallworlds.daoimpl.ItemsDaoImpl;
import com.smallworlds.daoimpl.SpacesDaoImpl;
import com.smallworlds.entities.Spaces;
import com.smallworlds.service.result.ServiceResult;
import org.jooq.types.ULong;
import org.red5.io.utils.ObjectMap;
import org.red5.logging.Red5LoggerFactory;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.service.IServiceCapableConnection;
import org.red5.server.api.so.ISharedObject;
import org.slf4j.Logger;
import org.springframework.context.ApplicationContext;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.smallworlds.SwmsCore.globalScope;
import static com.smallworlds.permissions.UserPermissions.BOOT_IMMUNITY;
import static com.smallworlds.permissions.UserPermissions.GUI_STAFF;
import static com.smallworlds.service.errors.ErrorCodes.DO_NOT_HAVE_PERMISSION;
import static com.smallworlds.service.errors.ErrorCodes.USER_NOT_FOUND;
import static org.red5.server.api.service.ServiceUtils.invokeOnAllConnections;
import static org.red5.server.api.service.ServiceUtils.invokeOnConnection;


public class HandlerChat extends MultiThreadedApplicationAdapter
{
	private final Logger log = Red5LoggerFactory.getLogger(HandlerChat.class);

	public HandlerChat()
	{
		log.info("swms ChatService created");
	}
	private ApplicationContext context;

	public ObjectMap<Object,Object> emote(Object[] params)
	{
		log.info("emote - params: {} ", new Object[]{ params});
		IScope scope = Red5.getConnectionLocal().getScope();
		IConnection conn = Red5.getConnectionLocal();
//		if (roomScope == null)
//			roomScope = conn.getScope();
//		if (conn != conn)
//		{
//			
//		}
//		IConnection[] mconnection = {conn};
//		System.out.print(conn.get("connection"));
//		IConnection allUsers = (IConnection) conn.get("connection");
		String uid = params[1].toString();
		Object emote = params[2];
		Object sticky = params[3];
	    Date now = new Date();
		ObjectMap<Object, Object> result = new ObjectMap<>();
		Object[] chatResult = new Object[] {notificationMessage(uid, emote, sticky, now, "emotes")};
//		args.add(chatMessage(uid, emote, sticky, now, "emotes"));
		//TODO Make sure this sent to everyone in the same scope
//		invokeConn.invoke("onChat", result);

		ISharedObject avatarSO = getSharedObject(scope, "Avatars");
//		Set<IConnection> connections = 	allUsers.getScope().getClientConnections();
		avatarSO.sendMessage("onChat", List.of(notificationMessage(uid, emote, sticky, now, "emotes")));
		avatarSO.setDirty(uid);

//		System.out.print(avatarSO.getAttributes());
//		SwmsCore.configureApplicationChat(connect, result);
//		Iterator<Entry<String, Object>> aviIterate = avatarSO.getAttributes().entrySet().iterator();
//		for (Iterator e =avatarSO.getAttributes().entrySet().iterator(); e.hasNext();)
//		{
		IServiceCapableConnection invokeConn = (IServiceCapableConnection) conn;
		Set<IConnection> connections = scope.getClientConnections();
//		for(IConnection connection : connections)
//		{
//			if(connection.isConnected()){
////				invokeConn.invoke("onChat", chatResult);
//
//			}
//
//		}
//		}
//		conn.notify();
//		conn.notifyAll();
//		invokeConn.notifyAll();
		result.put("success", true);
		return result;
		
	}

	static SayMessage chatMessage(Object uid, Object emote, Object sticky, Date now, String type) {
		return new SayMessage(
				emote.toString(),
				uid.toString(),
				false
		);
	}
	public static ObjectMap<Object, Object> notificationMessage(Object uid, Object emote, Object sticky, Date now, String type) {
		return new EmoteMessage(
				(emote == null) ? null : emote.toString(),
				(uid == null) ? null : uid.toString(),
				sticky != null && (boolean) sticky,
				type
		);
	}

	public Object say(Object[] params)
	{
		log.info("chat - params: {} ", new Object[]{ params});
		IScope scope = Red5.getConnectionLocal().getScope();
		IConnection conn = Red5.getConnectionLocal();
//		IConnection conn = Red5.getConnectionLocal();
//		IServiceCapableConnection invokeConn = (IServiceCapableConnection) conn;
		Object uid = params[1];
		Object text = params[2];
	    Date now = new Date();
//		ObjectMap<Object, Object> result = new ObjectMap<>();
		int userId = Integer.parseInt(String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("userId")));
		String sessionId = String.valueOf(Red5.getConnectionLocal().getClient().getAttribute("sessionId"));

		Object[] chatResult = new Object[] {chatMessage(uid, text, false, now, "says")};
		ISharedObject avatarSO = getSharedObject(scope, "Avatars");
		ISharedObject spaceSO = getSharedObject(scope, "Space");
		Object data = new Object[]{String.valueOf(uid), "Madison", "SmallWorlds", "Mod"};
			if (SwmsCore.sessionCheck(userId, sessionId))
				return new ServiceResult(false, 2, "Session expired");

		if (text.toString().startsWith("/set"))
		{

			//set speedScale 10
			//get speedScale from text
			ISharedObject avatar = getSharedObject(scope, "Avatar." + uid);
			String[] split = String.valueOf(text).split(" ");
//invokeOnClient(Red5.getConnectionLocal().getClient(), Red5.getConnectionLocal().getScope(), "GetGoldEvent", new Object[]{10});
invokeOnConnection("updateAttributeValue", new Object[]{"gold", split[1]});
			log.debug("Setting attribute: {}", split[1]);
			// get the value
			String value = split[2];
			if (split[1].equals("gold"))
			{
//				ISharedObject avi = getSharedObject(scope, "Avatar." + uid);
				Object[] goldResult = new Object[] {split[2]};
//				avatar.sendMessage("GetGoldEvent", List.of(goldResult));
//				avatar.setDirty(split[1]);
				//invoke only on this connection
				//updateAccountBalances
				IServiceCapableConnection invokeConn = (IServiceCapableConnection) conn;
//				Set<IConnection> connections = scope.getClientConnections();
//		for(IConnection connection : connections)
//		{
//			if(connection.isConnected()){
//				invokeConn.invoke("updateHeaderGoldAmount", goldResult);
//			}
//
//		}
//				avatar.sendMessage("updateAccountBalances", List.of(goldResult));
			IServiceCapableConnection sc = (IServiceCapableConnection) conn;
//        sc.invoke("updateAccountBalances");
////		avatar.sendMessage("updateAccountBalances", List.of(goldResult));
//				invokeOnAllConnections("updateHeaderGoldAmount", goldResult);
			}
			// set the value

			Object[] rewardResult = new Object[] {notificationMessage(uid, text, false, now, "reward")};
			Object[] challengeResult = new Object[] {notificationMessage(uid, text, false, now, "challenge")};
			Object[] usesResult = new Object[] {notificationMessage(uid, text, false, now, "uses")};
			Object[] emotesResult = new Object[] {notificationMessage(uid, text, false, now, "emotes")};
			Object[] errorResult = new Object[] {notificationMessage(uid, split[1] + " doesn't exist!", false, now, "error")};
			Object[] hiddenResult = new Object[] {notificationMessage(uid, "balanceUpdate", false, now, "hidden")};
			Object[] infoResult = new Object[] {notificationMessage(uid, split[1] + " set to " + value, false, now, "info")};
			Object[] converseResult = new Object[] {notificationMessage(uid, text, false, now, "converse")};
			Object[] shoutsResult = new Object[] {notificationMessage(uid, text, false, now, "shouts")};
			Object[] warnResult = new Object[] {notificationMessage(uid, text, false, now, "warn")};

			Object[] friendOnline = new Object[] {notificationMessage(uid, text, false, now, "hidden")};


//			avatarSO.sendMessage("onChat", List.of(rewardResult));
//			avatarSO.sendMessage("onChat", List.of(challengeResult));
//			avatarSO.sendMessage("onChat", List.of(usesResult));
//			avatarSO.sendMessage("onChat", List.of(emotesResult));
//			avatarSO.sendMessage("onChat", List.of(errorResult));
//			avatarSO.sendMessage("onChat", List.of(hiddenResult));
//			avatarSO.sendMessage("onChat", List.of(infoResult));
//			avatarSO.sendMessage("onChat", List.of(converseResult));
//			avatarSO.sendMessage("onChat", List.of(shoutsResult));
//			avatarSO.setDirty(String.valueOf(uid));
			// see if attributeNames matches split[1] without using contains
			AtomicBoolean exists = new AtomicBoolean(false);
			avatar.getAttributes().forEach((key, values) -> {
				if (key.matches(split[1])) {
					exists.set(true);
				}

					});
			if (exists.get()) {
				avatarSO.setDirty(String.valueOf(uid));
				avatar.setAttribute(split[1], value);
				avatar.setDirty(split[1]);
				invokeOnConnection("onChat", infoResult);
				exists.set(false);
			}
			else {
				invokeOnConnection("onChat", errorResult);
			}

		}
//		if (String.valueOf(text).contains("/reboot"))
//		{
//			String[] split = String.valueOf(text).split(" ");
//			if (split[1].equals("server"))
//			{
//				Runtime.getRuntime().exec(myShellScript);
//			}
//
//		}
		else if (text.toString().startsWith("/bc"))
		{
			AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
			int userI = Integer.parseInt(String.valueOf(conn.getClient()
					.getAttribute("userId")));
			boolean isStaff = false;

			ObjectMap<String, Boolean> permissions = avatarsDao.getUserPermissions(userI);

			for (Map.Entry<String, Boolean> entry : permissions.entrySet()) {
				if (entry.getKey().contains(GUI_STAFF)) {
					isStaff = true;
					break;
				}
			}

			if (isStaff) {
				// remove the /broadcast
				String message = String.valueOf(text).replace("/bc ", "");

				// broadcast to all users in app
				// get all users in app
//				globalScope = Red5.getConnectionLocal().getScope().getParent();
				globalScope.getClientConnections().stream().iterator().forEachRemaining(
						connection -> {
							// send message to each user
							invokeOnConnection(connection, "onChat", new Object[] {notificationMessage(userI, message, false, now, "warn")});
						}
				);
//				invokeOnAllConnections("onChat",  new Object[] {notificationMessage(uid, message, false, now, "warn")} );
			}


		}

		else if (text.toString().startsWith("/close")) {
			// restart the game
			String[] split = String.valueOf(text).split(" ");
//			if (!split[1].isBlank())
//			{
////				scope = Red5.getConnectionLocal().getScope().getName
////						scope = );
//				conn.getBasicScopes().forEachRemaining(
//			}
			AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
			int userI = Integer.parseInt(String.valueOf(conn.getClient()
					.getAttribute("userId")));
			boolean isStaff = false, isOwner = false;

			ObjectMap<String, Boolean> permissions = avatarsDao.getUserPermissions(userI);
			SpacesDaoImpl sdi = new SpacesDaoImpl();
			Spaces spaceEntity = sdi.selectById(Integer.parseInt(scope.getName()));
			if ( spaceEntity.getOwner_id() == userI)
				isOwner = true;
			for (Map.Entry<String, Boolean> entry : permissions.entrySet())
			{
				if (entry.getKey().contains(GUI_STAFF)) {
					isStaff = true;
					break;
				}
			}

			if (isStaff || isOwner) {
				//get shared Objects
				ISharedObject avatars = getSharedObject(scope, "Avatars");

				ISharedObject space = getSharedObject(scope, "Space");
				//get all users
				if (space.isAcquired())
					space.close();
				ISharedObject items = getSharedObject(scope, "Items");
				if (items != null) {
					for (String key : items.getAttributes().keySet()) {
//                if (!items.isAcquired())
//                    items.acquire();
//                if (!items.hasAttribute(key)) {
////                    items.removeAttribute(key);
//                }
						if (ItemsDaoImpl.isItemInSpace(ULong.valueOf(scope.getName()), key)) {
							ISharedObject item = getSharedObject(scope, "Item." + key);
							if (item != null) {
//								item.setAttribute("dirty", true);
								if (item.isAcquired()) {
//									item.close();
//									item.clear();
									item.release();

								}
////							item.clear();
////							item.close();
////							item.getStore().remove(key);
							}
//						}

//						this.getItemsFromID(roomScope, key);

							//get each uid

						}
						items.clear();
						items.close();
						items.release();
//					items.getStore().remove("Items");
					}
				}
					if (avatars != null) {
						for (String key : avatars.getAttributes().keySet()) {
							ISharedObject avatar = getSharedObject(scope, "Avatar." + key);
							if (avatar != null) {
								avatar.clear();
							}
						}
						avatars.clear();
					}
				// restart the game
				Set<IConnection> connections = conn.getScope().getClientConnections();
				for (IConnection connection : connections) {
					if (connection.isConnected()) {
						//avatar is in the same room
						invokeOnAllConnections("stop", new Object[]{"systemTerminating", "Server restarting!"});
						// THIS WORKS
//						invokeOnAllScopeConnections(globalScope, "stop", new Object[]{"systemTerminating", "Server restarting!"}, call -> {
//						});
					}
				}
			}


		}
		else if (text.toString().startsWith("/boot"))
		{
			String uid2 = text.toString().split(" ")[1];
			AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
			int userI = Integer.parseInt(String.valueOf(conn.getClient()
					.getAttribute("userId")));
			ObjectMap<String, Boolean> booterPerms = avatarsDao.getUserPermissions(userI);
			boolean isStaff = false;
			boolean bootImmunity = false;
			for (Map.Entry<String, Boolean> entry : booterPerms.entrySet())
			{
				if (entry.getKey().contains(GUI_STAFF)) {
					isStaff = true;
					break;
				}
			}
			ObjectMap<String, Boolean> booteePerms = avatarsDao.getUserPermissions(Integer.parseInt(uid2));
			for (Map.Entry<String, Boolean> entry : booteePerms.entrySet())
			{
				if (entry.getKey().contains(BOOT_IMMUNITY)) {
					bootImmunity = true;
					break;
				}
			}
//			ArrayList<ObjectMap<Object, Object>> booterPermsList = (ArrayList<ObjectMap<Object, Object>>) booter;
			// if uid2 is int
			// check if user is in the same space
			// check if user is in the same room
			//if uid2 matches all numbers
			System.out.println("uid2 " + uid2);
			System.out.println(uid2.matches("[0-9]+"));

			if ( isStaff && !bootImmunity && uid2.matches("[0-9]+"))
			{
				AvatarsDaoImpl booter = new AvatarsDaoImpl();
				AvatarsDaoImpl avatarboot = new AvatarsDaoImpl();
				// TODO FIX THIS, CHANGE TO AVATARID FROM UID
//				Avatars booterAvi = booter.getAvatarInfo(userI);
//				Avatars Aviboot = avatarboot.getAvatarInfo(Integer.parseInt(uid2));
					// is uid2 in the same space
					//
					ISharedObject avatars = getSharedObject(scope, "Avatars");
					if (avatars.getAttribute(uid2) != null)
					{
						if (avatars.getAttribute(String.valueOf(conn.getClient().getAttribute("userId"))) != null)
						{
							Set<IConnection> connections = conn.getScope().getClientConnections();
							for (IConnection connection : connections) {
								if (connection.isConnected())
								{
									//avatar is in the same room
//									invokeOnAllConnections("boot", new Object[]{Aviboot.getAvatar_id(), Aviboot.getFirstName(),
//											Aviboot.getLastName(), booterAvi.getFirstName() + " " + booterAvi.getLastName()});
								}
							}
						}
					}
					else
						return new ServiceResult(true, USER_NOT_FOUND );
					//TODO CHECK PERMISSIONS
//					log.info("getUserPermissions - params: {} ", avatarsDao.getUserPermissions(2));


					// CLEAN THIS UP


//					invokeOnAllConnections("boot", new Object[]{Aviboot.getAvatar_id(), Aviboot.getFirstName(),
//							Aviboot.getLastName(), booterAvi.getFirstName() + " " + booterAvi.getLastName()});


			}
			else if (isStaff && !bootImmunity && !uid2.matches("[0-9]+"))
			{
				String firstName = text.toString().split(" ")[1];
				String lastName = text.toString().split(" ")[2];


			}
			else
				return new ServiceResult(false, DO_NOT_HAVE_PERMISSION);
		}
//
//		if (String.valueOf(text).contains("/ban"))
//		{
//
//			String uid2 = text.toString().split(" ")[1];
//			/*  BAN
//				this.avatarId = param1;
//        	 	this.reason = param2;
//         		this.duration = param3; boolean
//         		this.permanent = param4;
//         		this.channelId = param5;
//         */
//			//get connection for user
//			Set<IConnection> connections = scope.getClientConnections();
//			for(IConnection connection : connections)
//			{
//				if(connection.isConnected()){
//					if (connection.getClient().getAttribute("UserId").equals(uid2))
//					{
////						IServiceCapableConnection invokeConn = (IServiceCapableConnection) connection;
//						if (connection instanceof IServiceCapableConnection invokeConn)
//							invokeConn.invoke("ban", new Object[]{uid2, "Madison", "SmallWorlds", "Mod"});
//					}
//				}
//			}

//			if (conn instanceof IServiceCapableConnection invokeConn)
//				invokeConn.invoke("ban", new Object[]{uid2, "Exploits", "10w", false});
//		}
		else if (String.valueOf(text).equals("!stop"))
		{
				if (conn instanceof IServiceCapableConnection invokeConn)
					invokeConn.invoke("stop", new Object[]{"spaceTerminating", "Space Rebooting!"});
		}
//		else if (String.valueOf(text).equals("!test"))
//		{
////			if (conn instanceof IServiceCapableConnection invokeConn)
////				invokeConn.invoke("findMyFriends", new Object[]{this});
////			invokeOnConnection("onChat", new Object[]{"friend.findMyFriends", this, null, this});
//			avatarSO.sendMessage("onChat", List.of(notificationMessage(0,false,false,new Date(),"findMyFriends")));
//
//		}
		else
		{
			avatarSO.sendMessage("onChat", List.of(chatResult));
			avatarSO.setDirty(String.valueOf(uid));
		}

//		//TODO Make sure this sent to everyone in the same scope
		IServiceCapableConnection invokeConn = (IServiceCapableConnection) conn;
		Set<IConnection> connections = scope.getClientConnections();
//		for(IConnection connection : connections)
//		{
//			if(connection.isConnected()){
//				invokeConn.invoke("onChat", chatResult);
//			}
//		}
//		result.put("success", true);
		
		return new ServiceResult();
		
	}
}
