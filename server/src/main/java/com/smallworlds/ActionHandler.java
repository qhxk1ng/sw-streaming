package com.smallworlds;

import com.smallworlds.daoimpl.AvadroidDaoImpl;
import com.smallworlds.daoimpl.AvatarsDaoImpl;
import com.smallworlds.daoimpl.ItemsDaoImpl;
import com.smallworlds.entities.Items;
import com.smallworlds.games.GameEvent;
import com.smallworlds.messaging.rso.models.SharedArrayCollectionItem;
import com.smallworlds.service.result.StringResult;
import org.jetbrains.annotations.NotNull;
import org.red5.io.utils.ObjectMap;
import org.red5.logging.Red5LoggerFactory;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.so.ISharedObject;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.*;

import static com.smallworlds.HandlerChat.chatMessage;

	// ...




public class ActionHandler extends MultiThreadedApplicationAdapter {

    //	Queue q = new Queue();
    private final Map<String, Object> actionData = null;
    private static final Logger log = Red5LoggerFactory.getLogger(ActionHandler.class);
	ISharedObject avatar = null;
	ISharedObject avatars = null;
	ISharedObject npc = null;
	ISharedObject items = null;
	ISharedObject itemSO = null;
	//	Object avatarActions = null;
	Object itemActions = null;
	ArrayList<Map<String, Object>> actionList = new ArrayList<>();
	ArrayList<Map<String, Object>> itemList = new ArrayList<>();

	private ExecutorService executorService = Executors.newFixedThreadPool(1);
	private BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>();

	// --- New members for follow behavior ---
	private final ScheduledExecutorService followScheduler = Executors.newScheduledThreadPool(Runtime.getRuntime().availableProcessors());
	private final Map<String, ScheduledFuture<?>> followTasks = new ConcurrentHashMap<>();
	private static final double FOLLOW_DISTANCE = 1.5; // How close the NPC gets before stopping
	private static final double FOLLOW_SPEED = 2.0; // Units per second

	public ActionHandler() {
	}

	IConnection conn = Red5.getConnectionLocal();

	public ObjectMap<Object, Object> toggleAvatarAction(Object[] params) {
		log.info("toggleAvatarAction - params {}", new Object[]{params});
		//Logic for data

		ObjectMap<Object, Object> result = new ObjectMap<>();
		result.put("data", "");
		result.put("success", true);
		return result;
	}

	public ObjectMap<Object, Object> requestAvatarEvent(Object[] params) {
		log.info("requestAvatarEvent - params {}", new Object[]{params});
		//Logic for data
		ObjectMap<Object, Object> result = new ObjectMap<>();
		result.put("data", "");
		result.put("success", true);
		return result;
	}

	public ObjectMap<Object, Object> requestAvatarAction(Object[] params) {
		log.info("requestAvatarAction - params {}", new Object[]{params});
		//Logic for data

		ObjectMap<Object, Object> result = new ObjectMap<>();
		result.put("data", "");
		result.put("success", true);
		return result;
	}

	public StringResult toggleItemAction(Object[] params) {
		log.info("toggleItemAction - params {}", new Object[]{params});
		String timeconfig = String.valueOf(params[0]);
		String itemID = String.valueOf(params[1]);
		int modelID = Integer.parseInt(String.valueOf(params[2]));
		String verb = String.valueOf(params[3]);
		Map<String, Object> actionData = (Map<String, Object>) params[4];
		IConnection conn = Red5.getConnectionLocal();
		IScope scope = conn.getScope();
//		log.info("Connection info {}", conn.getClient().getAttribute("userId"));
//		log.info("Session: {}", conn.getSessionId());
		String avatarId = String.valueOf(conn.getClient().getAttribute("avatarId"));
		if (actionData != null && actionData.containsKey("avatarId"))
			avatarId = String.valueOf(actionData.get("avatarId"));
		int uid = Integer.parseInt(String.valueOf(conn.getClient().getAttribute("userId")));
//		ObjectMap<Object, Object> result = new ObjectMap<>();
		ItemsDaoImpl item = new ItemsDaoImpl();
		Items itemInfo;
		if (itemID == null)
			itemInfo = item.getModelFromModelId(modelID);
		else
			itemInfo = item.getModelFromId(itemID);

		AvatarsDaoImpl avi = new AvatarsDaoImpl();

		String modelTags = itemInfo.getModel_tags();
		String NPC_avatarID = "";
		ISharedObject avatar = getSharedObject(scope, "Avatar." + avatarId);
		ISharedObject itemSO = getSharedObject(scope, "Item." + itemID);
		ISharedObject avatars = getSharedObject(scope, "Avatars");
		ISharedObject items = getSharedObject(scope, "Items");
		if (!avatars.isAcquired())
			avatars.acquire();
		if (!avatar.isAcquired())
			avatar.acquire();


		Object avatarActions = avatar.getAttribute("actions");
		if (itemSO != null) // Without this if, clothing will break!
		{
			if (!items.isAcquired())
				items.acquire();
			if (!itemSO.isAcquired())
				itemSO.acquire();
			itemActions = itemSO.getAttribute("actions");

		}

		String[] modelValues;
		if (modelTags != null) {
			modelValues = modelTags.split(",");
			List<String> mTags = Arrays.asList(modelValues);
		}
		ArrayList<Map<String, Object>> actionList = avi.getAvatarActions(avatarId);

//		Object[] payload = {"some random string for timeConfig", itemID};

		// AI logic
		if (actionData != null && item.isNPC(itemID)) {
			assert itemSO != null;
			if (toggleNPC(itemID, modelID, actionData, scope, avatarId, uid, item, avi, avatars, itemSO))
				return new StringResult();
		}
		// point stop thumbs up wave
//		2101 thumbs up, 2100 wave, 2099 stop 2098 point
		if (modelID == 2101) {
			// thumbs up
			if (avatar.getAttribute("animationState") == "stopped" || avatar.getAttribute("animation") != "LeftArmThumbs") {
				avatars.setDirty(String.valueOf(avatarId));

				avatar.beginUpdate();
				avatar.setAttribute("animation", "LeftArmThumbs");
				avatar.setAttribute("animationState", "started");
				avatar.endUpdate();
			} else {
				avatars.setDirty(String.valueOf(avatarId));
				avatar.beginUpdate();
				avatar.setAttribute("animation", "Idle");
				avatar.setAttribute("animationState", "stopped");
				avatar.endUpdate();
			}
			return new StringResult();
		} else if (modelID == 2100) {
			// wave
			if (avatar.getAttribute("animationState") == "stopped" || avatar.getAttribute("animation") != "LeftArmWave") {
				avatars.setDirty(String.valueOf(avatarId));
				avatar.beginUpdate();
				avatar.setAttribute("animation", "LeftArmWave");
				avatar.setAttribute("animationState", "started");
				avatar.endUpdate();
			} else {
				avatars.setDirty(String.valueOf(avatarId));
				avatar.beginUpdate();
				avatar.setAttribute("animation", "Idle");
				avatar.setAttribute("animationState", "stopped");
				avatar.endUpdate();
			}
			return new StringResult();
		} else if (modelID == 2099) {
			// stop
			if (avatar.getAttribute("animationState") == "stopped" || avatar.getAttribute("animation") != "LeftArmStop") {
				avatars.setDirty(String.valueOf(avatarId));
				avatar.beginUpdate();
				avatar.setAttribute("animation", "LeftArmStop");
				avatar.setAttribute("animationState", "started");
				avatar.endUpdate();
			} else {
				avatars.setDirty(String.valueOf(avatarId));
				avatar.beginUpdate();
				avatar.setAttribute("animation", "Idle");
				avatar.setAttribute("animationState", "stopped");
				avatar.endUpdate();
			}
			return new StringResult();
		} else if (modelID == 2098) {
			// point
			if (avatar.getAttribute("animationState") == "stopped" || avatar.getAttribute("animation") != "LeftArmPoint") {
				avatars.setDirty(String.valueOf(avatarId));
				avatar.beginUpdate();
				avatar.setAttribute("animation", "LeftArmPoint");
				avatar.setAttribute("animationState", "started");
				avatar.endUpdate();
			} else {
				avatars.setDirty(String.valueOf(avatarId));
				avatar.beginUpdate();
				avatar.setAttribute("animation", "Idle");
				avatar.setAttribute("animationState", "stopped");
				avatar.endUpdate();
			}
			return new StringResult();
		}

		if (item.isInSpace(itemID, avatarId))
			removeItemFromSpace(itemID);
		if (item.isInUse(itemID, avatarId)) {
//			avatar.beginUpdate();
			avatar.sendMessage("stopAction", List.of(new Object[]{itemID}));
			log.info("Item {} is in use; removing", itemID);
			return new StringResult(remove(itemID, avatarId, item, avi, avatar, avatars, actionList, -1));
		} else if (itemID != null) {
			ObjectMap<Object, Object> data;
			String confID;
			// Initialize tags
			for (int i = 0; i < actionList.size(); i++) {
				data = (ObjectMap<Object, Object>) actionList.get(i).get("data");
				if (data == null)
					continue;
				if (hasMatchingTags(Objects.requireNonNull(modelTags), actionList.get(i).get("tags"))) {
					log.debug("Same type of items - removing and adding item {}", itemID);
					confID = String.valueOf(actionList.get(i).get("id"));
					return new StringResult(removeCurrItem(itemID, avatarId, uid, item, avatar, avatars, actionList, confID));
				}

			}
			log.debug("Toggling new item {}", itemID);
			actionList.add(item.addToActions(itemID, avatarId, uid, false, itemInfo.getItem_config(), null, true, null));
			avatar.removeAttribute("actions");
			avatar.setAttribute("actions", actionList);
			avatar.setDirty("actions");
			triggerAttributes(actionList, avatar);
			avatar.release();
			item.updateItemUse(itemID, avatarId, true);
			return new StringResult();
		}

		return new StringResult();
	}

	private boolean toggleNPC(String itemID, int modelID, Map<String, Object> actionData, IScope scope, String avatarId, int uid, ItemsDaoImpl item, AvatarsDaoImpl avi, ISharedObject avatars, ISharedObject itemSO) {
		String NPC_avatarID;
		ArrayList<Map<String, Object>>
				itemList = new ArrayList<>();
		Object itemActions = itemSO.getAttribute("actions");
		ISharedObject items = getSharedObject(scope, "Items");
		ISharedObject itemsC = getSharedObject(scope, "Items.Controller");
		if (actionData.toString().contains("ai")) {
			// NPC LOGIC
			// check item id to see if it has NPC avatar_id
			NPC_avatarID = ItemsDaoImpl.getNPCAvatarId(itemID);
			if (itemActions != null)
				itemList = (ArrayList<Map<String, Object>>) itemActions;
			AvadroidDaoImpl npc = new AvadroidDaoImpl();
			if (NPC_avatarID != null && itemList.isEmpty()) {
				npc.setSharedNPC(scope, itemID, NPC_avatarID);
				if (!itemsC.isAcquired())
					itemsC.acquire();
				itemsC.sendMessage("waken", List.of(new Object[]{itemID}));
				items.setDirty(itemID);
				avatars.setDirty(avatarId);
				itemSO.setAttribute("actions", new ArrayList<>());
				itemSO.setDirty("actions");

				actionData.put("avatarId", NPC_avatarID);
				itemList.add(item.addToActions(itemID, avatarId, uid, false, null, null, true, actionData));
				itemSO.setAttribute("actions", itemList);

				itemSO.setDirty("actions");

				// toggle spawn of this NPC
				npc.spawn(scope, NPC_avatarID, itemID);
			} else if (NPC_avatarID != null && !itemList.isEmpty()) {
				// dismiss NPC
				dismissNPC(itemID, scope, itemSO, NPC_avatarID, itemsC, npc, items);

			} else {
				//create NPC avatar_id and save it to the item
				NPC_avatarID = avi.createNPCAvatarString(itemID);
				// then build the NPC Details, get model from itemID
				AvadroidDaoImpl aiDB = new AvadroidDaoImpl();
				switch (modelID) {
					// TODO actionData is not used yet
					case 1851, 1901 ->
						// Admin Cat NPC
							aiDB.generateNPC(itemID, "ai.pet.PetAvatar", NPC_avatarID, "cat", String.valueOf(avatarId));
					case 1852, 1899 ->
						// Admin Dog NPC
							aiDB.generateNPC(itemID, "ai.pet.PetAvatar", NPC_avatarID, "dog", String.valueOf(avatarId));
					case 1853, 1897, 2278, 2559, 2560, 2706, 3238, 3246 ->
						// Runway Female NPC 2
						//Runway Female NPC 1
						// Free Female Launch Pad
						// Entertainer Social Female Launch Pad
						// Conversationalist Social Female Launch Pad
						//Social Female Launch Pad
						// Admin Female NPC
							aiDB.generateNPC(itemID, "ai.npc.NPCAvatar", NPC_avatarID, "female", String.valueOf(avatarId));
					case 2499 ->
						// Advanced Social Female Launch Pad
							aiDB.generateNPC(itemID, "ai.npc.NPCAvatar", NPC_avatarID, "adv_female", String.valueOf(avatarId));
					case 1854, 1895, 2279, 2557, 2558, 2703, 3245 ->
						// Runway Male NPC 1
						// Free Male Launch Pad
						// Entertainer Social Male Launch Pad
						// Conversationalist Social Male Launch Pad
						// Social Male Launch Pad
						// Admin Male NPC
							aiDB.generateNPC(itemID, "ai.npc.NPCAvatar", NPC_avatarID, "male", String.valueOf(avatarId));
					case 2498 ->
						// Advanced Social Male Launch Pad
							aiDB.generateNPC(itemID, "ai.npc.NPCAvatar", NPC_avatarID, "adv_male", String.valueOf(avatarId));

				}
				// then toggle spawn of this NPC
				npc.setSharedNPC(scope, itemID, NPC_avatarID);
				npc.spawn(scope, NPC_avatarID, itemID);
				if (!itemsC.isAcquired())
					itemsC.acquire();
				itemsC.sendMessage("waken", List.of(new Object[]{itemID}));
				items.setDirty(itemID);
				avatars.setDirty(avatarId);
				itemSO.setAttribute("actions", new ArrayList<>());
				itemSO.setDirty("actions");

				actionData.put("avatarId", NPC_avatarID);

				itemList.add(item.addToActions(itemID, avatarId, uid, false, null, null, true, actionData));
				itemSO.setAttribute("actions", itemList);

				itemSO.setDirty("actions");
			}
			return true;
		}
		return false;
	}

	private void dismissNPC(String itemID, IScope scope, ISharedObject itemSO, String NPC_avatarID, ISharedObject itemsC, AvadroidDaoImpl npc, ISharedObject items) {
		npc.dismiss(scope, NPC_avatarID, itemID);
		if (!itemsC.isAcquired())
			itemsC.acquire();
		itemsC.sendMessage("waken", List.of(new Object[]{itemID}));

		items.setDirty(itemID);
		itemSO.setDirty("actions");
		itemSO.setAttribute("actions", new ArrayList<>());
	}

	private boolean hasMatchingTags(String modelTags, Object tags) {
		String[] modelTagsArray = modelTags.split(",");
		String[] tagsArray = ((String) tags).split(",");
		for (String modelTag : modelTagsArray) {
			for (String tag : tagsArray) {
				if (tag.equals("action_wearable_toggle") || tag.equals("actionbar") || tag.equals("clothing") || tag.equals("wear") ||
						tag.equals("consumable") || tag.equals("rare") || tag.equals("stackable"))
					continue;
				if (modelTag.equals(tag))
					return true;
			}
		}
		return false;
	}

	public void splitActionList(List<ArrayList> actionList) {
		int size = actionList.size();
		if (size > 1) {
			// If there are more than one actions in the list, split it into two
			List<ArrayList> firstHalf = actionList.subList(0, size / 2);
			List<ArrayList> secondHalf = actionList.subList(size / 2, size);
			// Process the first half and second half
		} else if (size == 1) {
			// If there is only one action in the list, process it
			ArrayList singleAction = actionList.get(0);
			// Process the single action
		}
		// If the actionList is empty, no action is taken
	}

	private String remove(String itemID, String avatarId, ItemsDaoImpl item, AvatarsDaoImpl avi, ISharedObject avatar, ISharedObject avatars, ArrayList<Map<String, Object>> actionlist, int index) {

		removeAActions(itemID, avatarId, item, avatar, actionlist);
		// Line below may be useful ? not sure if it did/does anything relating to the client
//			avatar.sendMessage("stopAction", List.of(new Object[]{actionList.get(pos), pos}));

		if (!avatar.isAcquired())
			avatar.acquire();
//
		ArrayList<Map<String, Object>> newList = new ArrayList<>(avi.getAvatarActions(avatarId));
		avatar.removeAttribute("actions");
		avatar.setAttribute("actions", newList);
		removeAttribute(avatar, itemID, item);
		avatar.setDirty("actions");

		if (avatar.isAcquired())
			avatar.release();
		return newList.toString();
	}

	private void removeAActions(String itemID, String avatarId, ItemsDaoImpl item, ISharedObject avatar, ArrayList<Map<String, Object>> actionlist) {
		actionlist.stream().<ArrayList<ObjectMap<Object, Object>>>map(action -> new ArrayList<>()).forEach(actions -> {
			avatar.removeAttribute("actions");
			avatar.setAttribute("actions", actions);

		});
		item.updateItemUse(itemID, avatarId, false);
	}

	private void removeAction(String itemID, String avatarId, @NotNull ArrayList<ObjectMap<Object, Object>> actionList, ItemsDaoImpl item, AvatarsDaoImpl avi, ISharedObject avatar, ISharedObject avatars, int index, boolean attribute) {
		// find index in actionList and remove
		for (int i = 0; i < actionList.size(); i++) {
			if (actionList.get(i).get("id").equals(itemID)) {
				// remove from actionList
				actionList.remove(i);
				break;
			}
		}
		// copy actionList to newList
		ArrayList<ObjectMap<Object, Object>> newList = new ArrayList<>(actionList);

		if (!avatars.isAcquired())
			avatars.acquire();
		if (!avatar.isAcquired())
			avatar.acquire();

		avatars.setDirty(avatarId);

		avatar.setDirty("actions");
		actionList.addAll(newList);
		avatar.setDirty("actions");
		avatar.setDirty("dirtySnapshot");
		avatar.setAttribute("actions", actionList);
		removeAttribute(avatar, itemID, item);
		avatars.setDirty(avatarId);

		if (avatar.isAcquired())
			avatar.release();
		if (avatars.isAcquired())
			avatars.release();
	}

	private String removeCurrItem(String itemID, String avatarId, int uid, ItemsDaoImpl item, ISharedObject avatar, ISharedObject avatars, ArrayList<Map<String, Object>> actionList, String confId) {

		// update db
		AvatarsDaoImpl avi = new AvatarsDaoImpl();
		ArrayList<Map<String, Object>> actionlist = new ArrayList<>(avi.getAvatarActions(avatarId));
		removeAActions(confId, avatarId, item, avatar, actionlist);
		removeAttribute(avatar, confId, item);
		item.updateItemUse(itemID, avatarId, true);
		// get actionlist
		ArrayList<Map<String, Object>> newList = new ArrayList<>(avi.getAvatarActions(avatarId));
		avatar.removeAttribute("actions");
//		avatar.setDirty("actions");
		avatar.setAttribute("actions", newList);
		avatar.setDirty("actions");
		triggerAttributes(newList, avatar);

		if (avatar.isAcquired())
			avatar.release();
		return actionList.toString();
	}

	private void removeAttribute(ISharedObject avatar, String itemID, ItemsDaoImpl item) {
		// get attributes for item
		String attributes = ItemsDaoImpl.getItemAttributes(itemID);
		String attributesSecondary = ItemsDaoImpl.getAttributeSecondary(itemID);
		if (attributes != null || attributesSecondary != null) {
			assert attributes != null;
			String[] attributesArray = attributes.split(",");
			String[] attributesSecondaryArray = attributesSecondary.split(",");
			if (attributesArray.length > 0)
				setAttributes(avatar, attributesArray);
			if (attributesSecondaryArray.length > 0)
				setAttributes(avatar, attributesSecondaryArray);

//			setAttributes(avatar, attributesArray);
//			setAttributes(avatar, attributesSecondaryArray);
		}

	}

	private void setAttributes(ISharedObject avatar, String[] attributesArray) {
//		ISharedObject avatars = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatars");
//		avatars.setDirty(String.valueOf(avatar.getAttribute("avatarId")));
		for (String attribute : attributesArray) {
			if (attribute.contains("+")) {
				// split the attribute at the +
				String[] tag = attribute.split("\\+");
				if (avatar.getAttribute(tag[0]) != null) {
					avatar.setAttribute(tag[0], Integer.parseInt(String.valueOf(avatar.getAttribute(tag[0]))) - Integer.parseInt(tag[1]));

					if (avatar.getAttribute(tag[0]).equals(0))
						avatar.removeAttribute(tag[0]);
					avatar.setDirty(tag[0]);
				}
			} else if (attribute.contains("-")) {
				// split the attribute at the +
				String[] tag = attribute.split("\\-");
				if (avatar.getAttribute(tag[0]) != null) {
					avatar.setAttribute(tag[0], Integer.parseInt(String.valueOf(avatar.getAttribute(tag[0]))) + Integer.parseInt(tag[1]));
				}
				if (avatar.getAttribute(tag[0]).equals(0))
					avatar.removeAttribute(tag[0]);
				avatar.setDirty(tag[0]);
			}
		}
	}

	public static void getAllAttributes(ArrayList<ObjectMap<Object, Object>> actionList, ISharedObject avatar) {
		// TODO Auto-generated method stub
		for (ObjectMap<Object, Object> action : actionList) {
			if (action.get("data") != null) {
				ObjectMap<Object, Object> dataList = (ObjectMap<Object, Object>) action.get("data");
				String attributes = String.valueOf(dataList.get("attributes"));
				String attributesSecondary = String.valueOf(dataList.get("attributesSecondary"));

				// get the attributes map in the actionList
//			ObjectMap<Object, Object> attributes = (ObjectMap<Object, Object>) action.get("attributes");
				// foreach comma separated attribute and secondary attribute
				String[] attributesArray = attributes.split(",");
				String[] attributesSecondaryArray = attributesSecondary.split(",");
				attributes(avatar, attributesArray);
				attributes(avatar, attributesSecondaryArray);

			}
		}
	}

	private void triggerAttributes(ArrayList<Map<String, Object>> actionList, ISharedObject avatar) {
		int lastEntry = actionList.size() - 1;
		Map<String, Object> dataList = (Map<String, Object>) actionList.get(lastEntry).get("data");
		if (dataList == null)
			return;
		String attributes = String.valueOf(dataList.get("attributes"));
		String attributesSecondary = String.valueOf(dataList.get("attributesSecondary"));
		// get the attributes map in the actionList
//			ObjectMap<Object, Object> attributes = (ObjectMap<Object, Object>) action.get("attributes");
		// foreach comma separated attribute and secondary attribute
		String[] attributesArray = attributes.split(",");
		String[] attributesSecondaryArray = attributesSecondary.split(",");
		attributes(avatar, attributesArray);
		attributes(avatar, attributesSecondaryArray);
	}

	private static void attributes(ISharedObject avatar, String[] attributesArray) {
		for (String attribute : attributesArray) {
			// if the attribute is a tag
			// find + in the attribute
			if (attribute.contains("+")) {
				// split the attribute at the +
				tagSplit(avatar, attribute);
			} else if (attribute.contains("-")) {
				String[] tag = attribute.split("\\-");
				if (avatar.getAttribute(tag[0]) != null) {
					// if the attribute is a number
					//increase the attribute by the number
//					if (isNumeric(tag[1])) {
					avatar.setAttribute(tag[0], Integer.parseInt(String.valueOf(avatar.getAttribute(tag[0]))) - Integer.parseInt(tag[1]));
//					}
				} else
					avatar.setAttribute(tag[0], Integer.parseInt(tag[1]) * -1);
				avatar.setDirty(tag[0]);
			}
		}
	}

	public static void tagSplit(ISharedObject avatar, String attribute) {
		String[] tag = attribute.split("\\+");
		if (avatar.getAttribute(tag[0]) != null) {
			// if the attribute is a number
			//increase the attribute by the number
//					if (isNumeric(tag[1])) {
			avatar.setAttribute(tag[0], Integer.parseInt(String.valueOf(avatar.getAttribute(tag[0]))) + Integer.parseInt(tag[1]));
//					}
		} else
			avatar.setAttribute(tag[0], tag[1]);
		avatar.setDirty(tag[0]);
	}

	private void removeItemFromSpace(String itemID) {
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

	public ObjectMap<Object, Object> stopItemAction(Object[] params) {
		log.info("stopItemAction - params {}", new Object[]{params});
		//Logic for data, (used for dismissing the item)
		String timeconfig = String.valueOf(params[0]);
		String itemId = String.valueOf(params[1]); // itemId or aid
		int modelID = Integer.parseInt(String.valueOf(params[2]));
		String verb = String.valueOf(params[3]); // itemId
		Object extraData = params[4];
		IConnection conn = Red5.getConnectionLocal();
		IScope scope = conn.getScope();
		log.info("Connection info {}", conn.getClient().getAttribute("userId"));
		log.info("Session: {}", conn.getSessionId());
		ISharedObject avatar = getSharedObject(scope, "Avatar." + conn.getClient().getAttribute("avatarId"));
		ISharedObject avatars = getSharedObject(scope, "Avatars");
		ISharedObject items = getSharedObject(scope, "Items");
		ISharedObject itemSO = getSharedObject(scope, "Item." + itemId);
		ISharedObject itemsC = getSharedObject(scope, "Items.Controller");
		String NPC_avatarID = ItemsDaoImpl.getNPCAvatarId(itemId);
//		String avatarId = String.valueOf(conn.getClient().getAttribute("avatar"));
		ObjectMap<Object, Object> result = new ObjectMap<>();
		ItemsDaoImpl item = new ItemsDaoImpl();
		switch (modelID) {
			//DISMISS NPC
			case 1851, 1901, 1852, 1899, 1853, 1897, 2278, 2559, 2560, 2706, 3238, 3246, 2499,
				 1854, 1895, 2279, 2557, 2558, 2703, 3245, 2498 -> {
				// dismiss the item
				AvadroidDaoImpl npc = new AvadroidDaoImpl();
				dismissNPC(itemId, scope, itemSO, NPC_avatarID, itemsC, npc, items);
			}
		}
		// Item check
//		Items itemInfo = item.getModelFromId(itemID);

//		String modelTags = itemInfo.getModel_tags();
//		String[] modelValues = modelTags.split(",");
//		List<String> mTags = Arrays.asList(modelValues);
		if (itemId == conn.getClient().getAttribute("avatarId")) {
			//verb is equal to itemId!

		}

		result.put("success", true);
		if (!avatar.isAcquired())
			avatar.acquire();
		if (!avatars.isAcquired())
			avatars.acquire();

		result.put("data", "");
		result.put("success", true);

		//			avatar.notify();
		return result;

	}

	public Object requestItemEvent(Object[] params) {
        log.info("requestItemEvent - params {}", new Object[]{params});
        conn = Red5.getConnectionLocal();
        //Logic for data
        Object itemId = params[1];
        Object method = params[2];
        Object data = params[3];
        ISharedObject item = getSharedObject(Red5.getConnectionLocal().getScope(), "Item." + itemId.toString());
        if (!item.isAcquired()) {
            item.acquire();
        }

        // if itemId = npcId then set npcId to itemId
        String NPC_avatarID = ItemsDaoImpl.getNPCAvatarId(itemId.toString());
        if (NPC_avatarID != null) {
            npc = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatar." + NPC_avatarID);
            avatars = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatars");
            if (!npc.isAcquired())
                npc.acquire();
            if (!avatars.isAcquired())
                avatars.acquire();
        }
        switch (method.toString()) {
            case "interactionMove" -> {
                // Stop any follow task if a direct move is issued
                stopFollowing(NPC_avatarID);

                // get the data from data
                // data = {aiAutoActive=false, priority=1.0, params={0={x=-7.640625, y=0.0, z=-5.34375}}}
                ObjectMap<Object, Object> dataMap = (ObjectMap<Object, Object>) data;
                ObjectMap<Object, Object> parameters = (ObjectMap<Object, Object>) dataMap.get("params");
                ObjectMap<Object, Object> param = (ObjectMap<Object, Object>) parameters.get(0);
                // set the npc position to the data
//				ObjectMap<Object, Object> position = new ObjectMap<>();
//				position.put("x", param.get("x"));
//				position.put("y", param.get("y"));
//				position.put("z", param.get("z"));
				avatars.setDirty(NPC_avatarID);
				npc.setDirty("pos");
				npc.setAttribute("pos", param);
            }
            case "interactionFollow" -> {
                // data = {aiAutoActive=false, targetId=tgirjpvnupcqzxgpkkuzsvmmifjjxbud}
                ObjectMap<Object, Object> dataMap = (ObjectMap<Object, Object>) data;
                String targetId = dataMap.get("targetId") != null ? dataMap.get("targetId").toString() : null;

                // If targetId is null, it's a request to stop following.
                if (targetId == null) {
                    stopFollowing(NPC_avatarID);
                    return new StringResult("ok");
                }

                // Start a new follow task
                startFollowing(NPC_avatarID, targetId);
            }
            case "interactionUse" -> {
                // ADMIN NPC USE ITEM
                // {effects=, priority=1.0, aiAutoActive=false, params={0=2091}, toggle=false}
                // {aiAutoActive=false, params={0=1344}}
                ObjectMap<Object, Object> dataMap = (ObjectMap<Object, Object>) data;
                ObjectMap<Object, Object> parameters = (ObjectMap<Object, Object>) dataMap.get("params");
                String modelId = parameters.get(0).toString();
                // TODO
                if (Objects.equals(dataMap.get("toggle"), true))
					toggleItemAction(new Object[]{null, null, modelId, "use", null});
				else
					requestItemAction(new Object[]{null, null, modelId, "use",
									new ObjectMap<>() {{
										put("avatarId", NPC_avatarID);
										put("data", data);
									}}
							}
					);
			}

			case "interactionUseItem" -> {
				// Basic use item, make the npc walk to item and use it
				ObjectMap<Object, Object> dataMap = (ObjectMap<Object, Object>) data;
				ObjectMap<Object, Object> parameters = (ObjectMap<Object, Object>) dataMap.get("params");
				ObjectMap<Object, Object> param = (ObjectMap<Object, Object>) parameters.get(0);

				avatars.setDirty(NPC_avatarID);
				npc.beginUpdate();
				npc.setAttribute("pos", param);
				npc.removeAttribute("widgetIcon");
				npc.setAttribute("widgetIcon", dataMap.get("icon"));
				npc.endUpdate();
			}

			case "interactionSay" -> {
				//data = {aiAutoActive=false, params={0=hi}}
				ObjectMap<Object, Object> dataMap = (ObjectMap<Object, Object>) data;
				ObjectMap<Object, Object> parameters = (ObjectMap<Object, Object>) dataMap.get("params");
				String param = parameters.get(0).toString();
				Object[] chatResult = new Object[]{chatMessage(NPC_avatarID, param, null, new Date(), "says")};
				avatars.sendMessage("onChat", List.of(chatResult));
				avatars.setDirty(NPC_avatarID);
			}
			case "interactionSeekAvatar" -> {
				// Move to current avatar..
				ObjectMap<Object, Object> dataMap = (ObjectMap<Object, Object>) data;
				// set the npc position to the data
				ISharedObject targetAvatar;
				String targetAvatarId;
				targetAvatar = getSharedObject(Red5.getConnectionLocal().getScope(), "Avatar." + conn.getClient().getAttribute("avatarId").toString());
				targetAvatarId = conn.getClient().getAttribute("avatarId").toString();
				if (!targetAvatar.isAcquired())
					targetAvatar.acquire();
				avatars.setDirty(NPC_avatarID);
				avatars.setDirty(targetAvatarId);
				npc.setDirty("pos");
				npc.setAttribute("pos", targetAvatar.getAttribute("pos"));
			}
			case "interactionFace" -> {
				//TODO  {params={0=180}, aiAutoActive=false}
				ObjectMap<Object, Object> dataMap = (ObjectMap<Object, Object>) data;
				ObjectMap<Object, Object> parameters = (ObjectMap<Object, Object>) dataMap.get("params");
				String direction = parameters.get(0).toString();
				avatars.setDirty(NPC_avatarID);
				npc.setDirty("angle");
				npc.setAttribute("angle", direction);
			}

			case "autoChange" -> {
				//TODO
				// data {aiAutoActive=true}
			}

			case "gameInfoRequest" -> {
                // The client is requesting the current state of the game.
                // We need to construct the game state object and send it back.

                // 1. Create the game state data structure.
                // This should match what the client's ScoreboardPanel expects.
                ObjectMap<String, Object> gameState = new ObjectMap<>();
                gameState.put("id", itemId.toString());
                gameState.put("joinable", true); // Or false, based on game logic
                gameState.put("status", "waiting"); // e.g., "waiting", "playing", "finished"
                gameState.put("teams", new ArrayList<>()); // Populate with team data if the game has started
                gameState.put("state", "idle"); // e.g., "idle", "countdown"
                gameState.put("playing", false); // Or true
                gameState.put("theme", "sciFi"); // Or other themes

                // 2. Wrap the state in a GameEvent, as the client expects.
				ArrayList<Object> gameEventPayload = new ArrayList<>();
                Object[] gS = new Object[]{gameState};
                gameEventPayload.add(new GameEvent("gameInfoUpdate", (ArrayList<Object>) List.of(gS)));


                // 3. Send the 'onEvent' message directly to the specific item's SharedObject.
                // The client-side item is listening for this.
                item.sendMessage("onEvent", gameEventPayload);

                return new StringResult("ok");
            }
			case "playerJoinRequest" -> {
//				return new StringResult("ok");
			}

		}
//		if (item.isAcquired())

//			item.release();

		ObjectMap<Object, Object> result = new ObjectMap<>();
//		ObjectMap<String, Object> dataMap = new ObjectMap<>();
//		dataMap.put("id", 1);
//		dataMap.put("joinable", true);
//		dataMap.put("status", null);
//		dataMap.put("teams", null);
//		dataMap.put("state", "idle");
//		dataMap.put("playing", false);

		result.put("data", "");
		result.put("success", true);
//		return new StringResult("ok");
		return result;

	}

	public Object requestItemAction(Object[] params) {
		log.info("requestItemAction - params {}", new Object[]{params});
		String timeconfig = String.valueOf(params[0]);
		String itemID = String.valueOf(params[1]);
		int modelID = Integer.parseInt(String.valueOf(params[2]));
		String verb = String.valueOf(params[3]);
		Map<String, Object> extraData = (Map<String, Object>) params[4];
//		String avatarId = String.valueOf(params[5]);

		//Logic for data

		IConnection conn = Red5.getConnectionLocal();
		IScope scope = conn.getScope();
//		log.info("Connection info {}", conn.getClient().getAttribute("userId"));
//		log.info("Session: {}", conn.getSessionId());
//		if (avatarId.isEmpty())
		String avatarId = String.valueOf(conn.getClient().getAttribute("avatarId"));
		if (extraData != null && extraData.containsKey("avatarId"))
			avatarId = String.valueOf(extraData.get("avatarId"));
		int uid = Integer.parseInt(String.valueOf(conn.getClient().getAttribute("userId")));

		ObjectMap<Object, Object> result = new ObjectMap<>();
		AvatarsDaoImpl avi = new AvatarsDaoImpl();
		ItemsDaoImpl item = new ItemsDaoImpl();
		// Item check
		// is itemID empty or null?


		Items itemInfo = (extraData != null && extraData.containsKey("avatarId")) ? item.getModelFromModelId(modelID) : item.getModelFromId(itemID);


		String NPC_avatarID = "";


		String modelTags = itemInfo.getModel_tags();

		String[] modelValues = modelTags.split(",");
		List<String> mTags = Arrays.asList(modelValues);
		ISharedObject avatar = getSharedObject(scope, "Avatar." + avatarId);
		ISharedObject avatars = getSharedObject(scope, "Avatars");
		ISharedObject itemSO = getSharedObject(scope, "Item." + itemID);
		ISharedObject items = getSharedObject(scope, "Items");
		ISharedObject itemsC = getSharedObject(scope, "Items.Controller");
		//matches "pick up" in the model tags

		//ctf game ctrl
		if (modelID == 1561) {
            items.setDirty(itemID);
//			itemSO.setAttribute("actions", new ArrayList<>());
//			itemSO.setDirty("actions");
//					itemSO.setAttribute("avatarId", NPC_avatarID);
//					itemSO.setDirty("avatarId");
//			extraData.put("avatarId", NPC_avatarID);
            if (itemActions != null && itemActions instanceof ArrayList) {//			itemActions = null;
                itemList = (ArrayList<Map<String, Object>>) itemActions;
            }
            itemList.add(item.addToActions(itemID, avatarId, uid, false, itemSO.getAttribute("configXML").toString(), null, true, null));
//					avatars.setDirty(avatarId);
            itemSO.setAttribute("actions", itemList);
            itemSO.setDirty("actions");

            // Get the Items.Controller SO and send the event there
            ISharedObject itemsController = getSharedObject(scope, "Items.Controller");
            if (!itemsController.isAcquired()) {
                itemsController.acquire();
            }
//waken itemId
            itemsController.sendMessage("waken", List.of(itemID));
            
            // The client expects 'routeExecute' with an array of parameters: [itemID, methodName, ...args]
            List<Object> paramsList = new ArrayList<>();
            paramsList.add(itemID);
            paramsList.add("gameInfoRequest");
            itemsController.sendMessage("onEvent", List.of(paramsList));
            return new StringResult("ok");
//			itemSO.close();
        }

        if (itemSO != null) // Without this if, clothing will break!
		{
			if (!items.isAcquired())
				items.acquire();
			if (!itemSO.isAcquired())
				itemSO.acquire();
			itemActions = itemSO.getAttribute("actions");

		}
		// if the item is a pickup item
		if (modelTags.matches(".*pickup.*")) {
			if (!itemsC.isAcquired())
				itemsC.acquire();
			itemsC.sendMessage("waken", List.of(new Object[]{itemID}));

			items.setDirty(itemID);
//			itemSO.setAttribute("actions", new ArrayList<>());
//			itemSO.setDirty("actions");
//					itemSO.setAttribute("avatarId", NPC_avatarID);
//					itemSO.setDirty("avatarId");
//			extraData.put("avatarId", NPC_avatarID);
			if (itemActions != null && itemActions instanceof ArrayList) {//			itemActions = null;
				itemList = (ArrayList<Map<String, Object>>) itemActions;
			}
			itemList.add(item.addToActions(itemID, avatarId, uid, false, null, null, true, null));
//					avatars.setDirty(avatarId);
			itemSO.setAttribute("actions", itemList);
			itemSO.setDirty("actions");
			// remove item for 5 seconds
//			itemSO.close();
			items.removeAttribute(itemID);
			ObjectMap<Object, Object> itemmap = new ObjectMap<>();
//append explicit class name to avoid class cast exception
//                            itemmap.keySet().add("com.smallworlds.messaging.rso.models.SharedArrayCollectionItem");
//                            itemmap.put("com.smallworlds.messaging.rso.models.SharedArrayCollectionItem", null);

			Items finalItemInfo = itemInfo;
			new Timer(true).schedule(
					new TimerTask() {
						@Override
						public void run() {

							try {
								SharedArrayCollectionItem itemarr = new SharedArrayCollectionItem(itemID, finalItemInfo.getItem_cid());
								items.setAttribute(itemID, itemarr);
								items.setDirty(itemID);
//								item.getItemsFromID(Red5.getConnectionLocal().getScope(), itemID);
								itemSO.removeAttribute("actions");
								itemSO.setDirty("actions");
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
					},
					5000
			);

			return new StringResult();
		}
		int index = -1;
		if (avatar != null) {
			if (!avatar.isAcquired())
				avatar.acquire();
			if (!avatars.isAcquired())
				avatars.acquire();

			Object avatarActions = avatar.getAttribute("actions");
			ArrayList<Map<String, Object>> actionList = (ArrayList<Map<String, Object>>) avatarActions;
			if (verb.equals("use")) {
				// TODO if item id is already in the list, trigger off the id

				for (Map<String, Object> action : actionList) {
					if (action.isEmpty())
						continue;
					if (action.get("id").equals(itemID) || action.get("id") == null) {
						if (!mTags.contains("turret")) {
							result.put("success", false);
							result.put("data", "Item already in action list");
						} else {
							index = actionList.indexOf(action);
							avatars.setDirty(String.valueOf(avatarId));
							removeFromActions(itemID, avatarId, actionList, item, avi, avatar, avatars, 0, index);
							removeAttribute(avatar, itemID, item);
							log.debug("Turret {} removed", itemID);
							result.put("success", true);
						}
						return result;
					}
				}


			}
			if (extraData != null) {


				//TODO check attributes of item and of target avatar + implement a switch case for model for timing
				if (item.isNPC(itemID)) {
					if (toggleNPC(itemID, modelID, extraData, scope, avatarId, uid, item, avi, avatars, itemSO))
						return new StringResult();
				}

				if (extraData.containsKey("hasHit") && extraData.containsKey("pos") && extraData.containsKey("targetId")) {
					// SHOOTING LOGIC
					if (item.isInSpace(itemID, avatarId))
						removeItemFromSpace(itemID);
					String avatarHit = String.valueOf(extraData.get("targetId"));
					ISharedObject targetAvatar = getSharedObject(scope, "Avatar." + avatarHit);
					if (!targetAvatar.isAcquired())
						targetAvatar.acquire();
					Object TavatarActions = targetAvatar.getAttribute("actions");
					ArrayList<Map<String, Object>> TactionList = (ArrayList<Map<String, Object>>) TavatarActions;

					Object pos = extraData.get("pos");
//				String x = String.valueOf(pos.get("x"));
//				String y = String.valueOf(pos.get("y"));
//				String z = String.valueOf(pos.get("z"));
					Object hasHit = extraData.get("hasHit");
					if (hasHit.equals(true)) {
						if (checkAttributes(itemID, targetAvatar, TactionList))
							TactionList.add(item.addToActions(itemID, avatarHit, -1, true, null, pos, true, null));
						else
							TactionList.add(item.addToActions(itemID, avatarHit, -1, true, null, pos, false, null));
//					item.updateItemUse(itemID, avatarHit, true);

						targetAvatar.setAttribute("actions", TactionList);
						targetAvatar.setDirty("actions");
						// get last index of TactionList
						index = TactionList.size() - 1;
						removeFromActions(itemID, avatarHit, TactionList, item, avi, targetAvatar, avatars, 10000, index);
						triggerAttributes(TactionList, targetAvatar);
						result.put("success", true);
						return result;

					}
				}

			}
			//Dances
			if (modelID == 2102 || modelID == 2103 || modelID == 2104) {
				if (item.isInSpace(itemID, avatarId))
					removeItemFromSpace(itemID);

				if (modelID == 2102) {
					//Dance 1
					if (avatar.getAttribute("animationState") == "stopped" || avatar.getAttribute("animation") != "Dance 1") {
						avatars.setDirty(String.valueOf(avatarId));

						avatar.beginUpdate();
						avatar.setAttribute("animation", "Dance 1");
						avatar.setAttribute("animationState", "started");
						avatar.endUpdate();
//				avatar.setDirty("actions");

					} else {
						avatars.setDirty(String.valueOf(avatarId));
						avatar.beginUpdate();
						avatar.setAttribute("animation", "Idle");
						avatar.setAttribute("animationState", "stopped");
						avatar.endUpdate();
					}
				}

				if (modelID == 2103) {
					//Dance 2
					if (avatar.getAttribute("animationState") == "stopped" || avatar.getAttribute("animation") != "Dance 2") {
						avatars.setDirty(String.valueOf(avatarId));
						avatar.beginUpdate();
						avatar.setAttribute("animation", "Dance 2");
						avatar.setAttribute("animationState", "started");
						avatar.endUpdate();
//					 avatar.setDirty("actions");

					} else {
						avatars.setDirty(String.valueOf(avatarId));
						avatar.beginUpdate();
						avatar.setAttribute("animation", "Idle");
						avatar.setAttribute("animationState", "stopped");
						avatar.endUpdate();
//					 avatar.setDirty("actions");
//					 avatar.setDirty("animationState");
					}
				}
				if (modelID == 2104) {
					//Dance 3
					if (avatar.getAttribute("animationState") == "stopped" || avatar.getAttribute("animation") != "Dance 3") {
						avatars.setDirty(String.valueOf(avatarId));
						avatar.beginUpdate();
						avatar.setAttribute("animation", "Dance 3");
						avatar.setAttribute("animationState", "started");
						avatar.endUpdate();
//					avatar.setDirty("actions");
					} else {
						avatars.setDirty(String.valueOf(avatarId));
						avatar.beginUpdate();
						avatar.setAttribute("animation", "Idle");
						avatar.setAttribute("animationState", "stopped");
						avatar.endUpdate();
//					avatar.setDirty("actions");
//					avatar.setDirty("animationState");
					}
				}
			} else if (extraData == null) {

				boolean isNotTriggered = false;
				// turrets
				if (mTags.contains("turret")) {
					// find the turret tags in actionList
//					for (int i = 0; i < actionList.size(); i++) {
//						if (actionList.get(i).get("tags").toString().contains("turret")) {
//							removeAttribute(actionList, avatar, itemID, item);
//							removeFromActions(itemID, avatarId, actionList, item, avi, avatar, avatars, 0, i);
//						} else
//							isNotTriggered = true;
//					}
//					if (isNotTriggered) {
					index = actionList.size() - 1;

					actionList.add(item.addToActions(itemID, avatarId, -1, true, null, null, true, extraData));
					if (modelID != 2161) {
						removeFromActions(itemID, avatarId, actionList, item, avi, avatar, avatars, 10000, index);
					}
//					}
				} else {
//					actionList.add(item.addToActions(itemID, avatarId, uid,false, null, null, true, actionData));
					// add to front of actionList
					index = 0;
				}


				if (modelTags.matches(".*emote.*")) {
					if (item.isInSpace(itemID, avatarId))
						removeItemFromSpace(itemID);
					// add to queue
//					q.enqueue(itemID, String.valueOf(index));
					// make this multi-threaded

					actionList.add(item.addToActions(itemID, avatarId, -1, true, null, null, true, extraData));
					removeFromActions(itemID, avatarId, actionList, item, avi, avatar, avatars, 5000, index);
				}

				// food and such
				if (mTags.contains("usable") || mTags.contains("edible")) {
					if (item.isInSpace(itemID, avatarId))
						removeItemFromSpace(itemID);

					removeFromActions(itemID, avatarId, actionList, item, avi, avatar, avatars, 10000, index);

					if (mTags.contains("useable") && !mTags.contains("reusable") || mTags.contains("edible") && !mTags.contains("rare"))
						item.removeFromInventory(itemID, avatarId);

				}
//				if (isNotTriggered)
				triggerAttributes(actionList, avatar);
//				else
				//figure out turret attributes


//			avatar.setDirty("actions");
// get the last entry in the list
//			ObjectMap<Object, Object> action = actionList.get(actionList.size() - 1);


				// delimit the attributes map by + or - and , then  add to the list

//			String[] delimited = attributes.split("\\+|\\-");
//			String[] attributesArray = attributes.toString().split(delimiter);
				// get the attributes map in the actionList
				// get the attributes map in the actionList
//			String[] attributesArray = action.split(delimiter);

				avatar.setDirty("actions");

			}
			if (mTags.contains("emote") && avi.isNPCAvatar(avatarId)) {
				index = actionList.size() - 1;
//				ObjectMap<Object, Object> model = new ObjectMap<>();
//				model.put("modelID", modelID);
//				itemID = String.valueOf(modelID);
				actionList.add(item.addToActions(String.valueOf(modelID), avatarId, -1, true, null, null, true, null));
//				avatar.removeAttribute("actions");
//				avatar.setDirty("actions");
				avatar.setAttribute("actions", actionList);
				avatar.setDirty("actions");
				// add to queue
//					q.enqueue(itemID, String.valueOf(index));
//				remove(itemID, avatarId, item, avi, avatar, avatars, actionList);
				removeFromActions(String.valueOf(modelID), avatarId, actionList, item, avi, avatar, avatars, 5000, index);

			}

//		try {
//			avatar.wait(500);
//		} catch (InterruptedException e) {
//			Thread.currentThread().interrupt();
//		}
//		avatar.notifyAll();

			result.put("data", modelID);

//			if (mTags.contains("emote")) {
//				Object[] req = new Object[]{timeconfig, itemID, modelID, "stop", 600};
////			stopItemAction(req);
//			}
		}
		if (verb.equals("try")) {
			// try on clothing
			if (extraData != null) {
				if (extraData.get("itemConfig") != null) {
					String itemConfig = extraData.get("itemConfig").toString();
					actionList.add(item.addToActions(itemID, avatarId, -1, true, itemConfig, null, true, actionData));
				} else
					actionList.add(item.addToActions(itemID, avatarId, -1, true, null, null, true, actionData));

				index = actionList.size() - 1;
				removeFromActions(itemID, avatarId, actionList, item, avi, avatar, avatars, 20000, index);

				assert avatar != null;
				avatar.setDirty("actions");

			}
		}
//		avatar.setDirty("actions");

//		item.updateItemUse(itemID, avatarId, true);
		result.put("success", true);

		return result;

//		return result;
	}


	private boolean checkAttributes(String itemID, ISharedObject targetAvatar, ArrayList<Map<String, Object>> tavatarActions) {
		// speed, health, frost, fire, nature, shadow, arcane are keys in targetAvatar attributes
		String attributes = ItemsDaoImpl.getItemAttributes(itemID);
		String attributesSecondary = ItemsDaoImpl.getAttributeSecondary(itemID);

		String[] attributesArray = attributes.split(",");
		String[] attributesSecondaryArray = attributesSecondary.split(","); // speed & health don't need to check for guns
		for (String sattribute : attributesSecondaryArray) {
			if (sattribute.contains("+"))
				return true;
		}
		for (String attribute : attributesArray) {
			if (attribute.contains("+") || attribute.contains("-")) {
				// split the attribute at the +
				String[] tag = attribute.split("\\+|\\-");
				if (targetAvatar.getAttribute(tag[0]) != null)
					return Integer.parseInt(String.valueOf(targetAvatar.getAttribute(tag[0]))) < Integer.parseInt(tag[1]);
				else
					return true;
			}
		}
//		for (String attribute : attributesSecondaryArray)
//		{
//			if (attribute.contains("+") || attribute.contains("-"))
//			{
//				// split the attribute at the +
//				String[] tag = attribute.split("\\+|\\-");
//				if (targetAvatar.getAttribute(tag[0]) != null)
//					return Integer.parseInt(String.valueOf(targetAvatar.getAttribute(tag[0]))) > Integer.parseInt(tag[1]);
//			}
//		}

		return false;
	}

//	private void checkItemAttribute(String itemID, ISharedObject targetAvatar, String attribute) {
//		String attributes = ItemsDaoImpl.getItemAttributes(itemID);
//		String attributesSecondary = ItemsDaoImpl.getAttributeSecondary(itemID);
//
//		String[] attributesArray = attributes.split(",");
//		String[] attributesSecondaryArray = attributesSecondary.split(",");
//
//	}
private void stopFollowing(String npcId) {
        if (npcId == null) return;

        ScheduledFuture<?> existingTask = followTasks.remove(npcId);
        if (existingTask != null) {
            existingTask.cancel(false);
            log.info("Stopped follow task for NPC {}", npcId);
        }
    }

    private void startFollowing(String npcId, String targetId) {
        if (npcId == null || targetId == null) return;

        // Stop any previous follow task for this NPC
        stopFollowing(npcId);

        log.info("Starting follow task for NPC {} to follow {}", npcId, targetId);

        Runnable followTask = () -> {
            try {
                IConnection currentConn = Red5.getConnectionLocal();
                if (currentConn == null) return; // Cannot proceed without a connection context
                IScope scope = currentConn.getScope();

                ISharedObject npcSO = getSharedObject(scope, "Avatar." + npcId);
                ISharedObject targetSO = getSharedObject(scope, "Avatar." + targetId);
                ISharedObject avatarsSO = getSharedObject(scope, "Avatars");

                if (npcSO == null || targetSO == null || !targetSO.isAcquired()) {
                    log.warn("Follow task: SO not available for NPC {} or Target {}", npcId, targetId);
                    return;
                }

                Vector3D npcPos = Vector3D.fromObject(npcSO.getAttribute("pos"));
                Vector3D targetPos = Vector3D.fromObject(targetSO.getAttribute("pos"));

                if (npcPos == null || targetPos == null) return;

                double distance = npcPos.distance(targetPos);

                // If close enough, just face the target and stop moving.
                if (distance <= FOLLOW_DISTANCE) {
                    double angle = Math.toDegrees(Math.atan2(targetPos.x - npcPos.x, targetPos.z - npcPos.z));
                    npcSO.setAttribute("angle", angle);
                    npcSO.setDirty("angle");
                    avatarsSO.setDirty(npcId);
                    return;
                }

                // Calculate direction and next position
                Vector3D direction = targetPos.subtract(npcPos).normalize();
                Vector3D nextPos = npcPos.add(direction.multiply(FOLLOW_SPEED * 1.0)); // 1.0s interval

                // Calculate angle to face the direction of movement
                double angle = Math.toDegrees(Math.atan2(direction.x, direction.z));

                npcSO.beginUpdate();
                npcSO.setAttribute("pos", nextPos.toMap());
                npcSO.setAttribute("angle", angle);
                npcSO.endUpdate();

                avatarsSO.setDirty(npcId);

            } catch (Exception e) {
                log.error("Error in follow task for NPC {}", npcId, e);
                // Stop the task if it errors out to prevent log spam
                stopFollowing(npcId);
            }
        };

        // Schedule the task to run every second
        ScheduledFuture<?> taskFuture = followScheduler.scheduleAtFixedRate(followTask, 0, 1, TimeUnit.SECONDS);
        followTasks.put(npcId, taskFuture);
    }

    // --- New inner helper class for vector math ---
    private static class Vector3D {
        double x, y, z;

        Vector3D(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        static Vector3D fromObject(Object obj) {
            if (obj instanceof Map<?, ?> map) {
                double x = ((Number) map.getOrDefault("x", null)).doubleValue();
                double y = ((Number) map.getOrDefault("y", null)).doubleValue();
                double z = ((Number) map.getOrDefault("z", null)).doubleValue();
                return new Vector3D(x, y, z);
            }
            return null;
        }

        Vector3D subtract(Vector3D other) {
            return new Vector3D(this.x - other.x, this.y - other.y, this.z - other.z);
        }

        Vector3D add(Vector3D other) {
            return new Vector3D(this.x + other.x, this.y + other.y, this.z + other.z);
        }

        Vector3D multiply(double scalar) {
            return new Vector3D(this.x * scalar, this.y * scalar, this.z * scalar);
        }

        double magnitude() {
            return Math.sqrt(x * x + y * y + z * z);
        }

        Vector3D normalize() {
            double mag = magnitude();
            if (mag == 0) return new Vector3D(0, 0, 0);
            return new Vector3D(x / mag, y / mag, z / mag);
        }

        double distance(Vector3D other) {
            return this.subtract(other).magnitude();
        }

        Map<String, Double> toMap() {
            Map<String, Double> map = new HashMap<>();
            map.put("x", this.x);
            map.put("y", this.y);
            map.put("z", this.z);
            return map;
        }
    }

	private void removeFromActions(String itemID, String avatarId, ArrayList<Map<String, Object>> actions, ItemsDaoImpl item, AvatarsDaoImpl avi, ISharedObject avatar, ISharedObject avatars, int delay, int index) {
//		queue.add(() -> {
//			try {
//				remove(itemID, avatarId, item, avi, avatar, avatars, actions);
//			} catch (Exception e) {
//				e.printStackTrace();
//			}
//		});
//
//		if (executorService.isShutdown()) {
//			executorService = Executors.newFixedThreadPool(1);
//		}
//
//		executorService.submit(() -> {
//			try {
//				Thread.sleep(delay);
//				Runnable task;
//				while ((task = queue.poll()) != null) {
//					task.run();
//				}
//			} catch (InterruptedException e) {
//				Thread.currentThread().interrupt();
//			}
//		});

		new java.util.Timer().schedule(
				new java.util.TimerTask() {
					@Override
					public void run() {

						try {
							remove(itemID, avatarId, item, avi, avatar, avatars, actions, index);
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				},
				delay
		);
	}
	public ObjectMap<Object,Object> getItemActions(Object[] params)
	{
		log.info("getItemActions - params {}", new Object[]{params});
		String timeconfig = String.valueOf(params[0]);
		String[] modelIds = {String.valueOf(params[1])};
		String models = String.join(",", modelIds);
		ObjectMap<Object, Object> result = new ObjectMap<>();
		Object[] List = new Object[]{};
		// get the length of object[]
//		int length = Array.getLength(modelIds);
		int count = 0;
		for( int i= 0; i < models.length(); i++)
		{
			if(models.charAt(i) == ',')
				count++;
		}
		List<ObjectMap<Object, Object>> actionList;
		ItemsDaoImpl itemsDao = new ItemsDaoImpl();
////		Items itemData = itemsDao.getItemActions(models);
//		if (count > 1)
//		{
//			for(int i = 0; i < count + 1; i++)
//			{
//
//			}
//		}
//		else
//		{
//			ObjectMap<Object, Object> data = new ObjectMap<>();
////			ItemsDaoImpl itemsDao = new ItemsDaoImpl();
////			Items itemData = itemsDao.getItemActions(models);
////			dataList(data, itemData);
////			List = new Object[]{data};
//			List = new Object[]{data};
//
//		}
		actionList = itemsDao.getItemActions(models);

//		ObjectMap<Object, Object> actions = new ObjectMap<>();
//		actions.put("success", true);
		result.put("list", actionList);
		result.put("success", true);
		return result;
	}
}
	
		// if