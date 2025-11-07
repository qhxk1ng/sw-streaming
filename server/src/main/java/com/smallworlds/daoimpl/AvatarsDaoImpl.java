package com.smallworlds.daoimpl;

import com.smallworlds.ActionHandler;
import com.smallworlds.HandlerChat;
import com.smallworlds.SwmsCore;
import com.smallworlds.db.api.Tables;
import com.smallworlds.db.api.tables.records.AvatarsRecord;
import com.smallworlds.db.api.tables.records.ItemsRecord;
import com.smallworlds.entities.Spaces;
import com.smallworlds.entities.avatar.Avatars;
import com.smallworlds.entity.avatar.outfit.dao.data.Outfit;
import com.smallworlds.entity.avatar.xp.core.dao.data.AvatarXP;
import com.smallworlds.entity.item.core.dao.data.Item;
import com.smallworlds.entity.item.detail.service.data.ItemDetails;
import com.smallworlds.entity.item.inventory.exernal.amf.result.InventoryItemResult;
import com.smallworlds.entity.item.model.Model;
import com.smallworlds.listeners.avatarListener;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.util.ConnectionConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jooq.*;
import org.jooq.Record;
import org.jooq.impl.DSL;
import org.jooq.types.UInteger;
import org.jooq.types.ULong;
import org.red5.io.utils.ObjectMap;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.so.ISharedObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Date;

import static com.smallworlds.db.api.Tables.*;
import static com.smallworlds.db.api.tables.Ai.AI;
import static com.smallworlds.db.api.tables.AvatarPets.AVATAR_PETS;
import static com.smallworlds.db.api.tables.Users.USERS;
import static com.smallworlds.permissions.UserPermissions.*;
import static com.smallworlds.service.errors.ErrorCodes.INTERNAL_ERROR;
import static org.red5.server.api.service.ServiceUtils.invokeOnConnection;

public class AvatarsDaoImpl extends MultiThreadedApplicationAdapter {
	private static final Logger log = LoggerFactory.getLogger(SwmsCore.class);

	ObjectMap<String, Object> pos = new ObjectMap<>();

    public static Object addMissionKey(String missionId, String name, String ttl, String visible, String aid)
	{
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			//avatarMissionKeys::create(['avatar_id' => session('avatar'), 'missionkey_key' => $name, 'missionkey_visible' => $visible, 'missionkey_expires' => date('Y-m-d H:i:s', time() + $ttl), 'missionkey_mission_id' => $missionId]);
			ctx.insertInto(AVATAR_MISSION_KEYS, AVATAR_MISSION_KEYS.AVATAR_ID, AVATAR_MISSION_KEYS.MISSIONKEY_KEY, AVATAR_MISSION_KEYS.MISSIONKEY_VISIBLE, AVATAR_MISSION_KEYS.MISSIONKEY_EXPIRES, AVATAR_MISSION_KEYS.MISSIONKEY_MISSION_ID)
					.values(aid, name, visible, LocalDateTime.parse(LocalDateTime.parse(LocalDateTime.now().format(DateTimeFormatter.ofPattern("Y-m-d H:i:s"))) + ttl), ULong.valueOf(missionId))
					.execute();
			return new ServiceResult();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return new ServiceResult(false, INTERNAL_ERROR);
    }

		public static ArrayList<Object> viewAvatars(ArrayList<String> aids)
		{
			try (Connection connection = ConnectionConfiguration.getConnection()) {
				DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
				Object[] avatar = new Object[13];
				Object[] pet = new Object[13];
				Object[] npc = new Object[13];
				Object[] db = new Object[13];
				//convert arraylist to a collection
				Collection<String> aidCollection;
                aidCollection = aids;
                ArrayList<Object> avatars = new ArrayList<>();
				for (String aid : aids) {
					db[0] = "block_blocked_avatar_id";
					db[1] = "avatar_name_instance";
					db[2] = "avatar_details";
					db[3] = "avatar_fname";
					db[4] = "avatar_head_postfix";
					db[5] = "avatar_thumb_postfix";
					db[6] = "avatar_home_space_id";
					db[7] = "avatar_id";
					db[8] = "avatar_snapshot_postfix";
					db[9] = "avatar_online";
					db[10] = "avatar_online_timestamp";
					db[11] = "avatar_lname";
					db[12] = "friend_friend_avatar_id";
				}
				avatars.add(db);
		

				//JUST print each value in aids
				for (String aid : aids) {
					if (aid.contains("null")) {
						//skip this iteration
						continue;
					}
					// remove any [ and ] characters
					aid = aid.replaceAll("[\\[\\]]", "");
					// if ctx fetch exists:
					if (!ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(aid)).fetch().isEmpty()) {
						ctx.select()
								.from(AVATARS)
								.where(AVATARS.AVATAR_ID.eq(aid))
								.fetch()
								.forEach(record -> {
									avatar[0] = "null";
									avatar[1] = record.get(AVATARS.NAMEINSTANCE);
									avatar[2] = "";
									avatar[3] = record.get(AVATARS.FIRSTNAME);
									avatar[4] = record.get(AVATARS.HEADPOSTFIX);
									avatar[5] = record.get(AVATARS.THUMBURL);
									avatar[6] = record.get(AVATARS.HOMESPACEID);
									avatar[7] = record.get(AVATARS.AVATAR_ID);
									avatar[8] = record.get(AVATARS.SNAPSHOTPOSTFIX);
									avatar[9] = false;
									avatar[10] = null;
									avatar[11] = record.get(AVATARS.LASTNAME);
									avatar[12] = record.get(AVATARS.AVATAR_ID);
								});
						avatars.add(avatar);

					}
					// do the same for pet
					if (!ctx.select().from(AVATAR_PETS).where(AVATAR_PETS.STRINGID.eq(aid)).fetch().isEmpty()) {
						ctx.select()
								.from(AVATAR_PETS)
								.where(AVATAR_PETS.STRINGID.eq(aid))
								.fetch()
								.forEach(record -> {
									pet[0] = null;
									pet[1] = null;
									pet[2] = record.get(AVATAR_PETS.NAME);
									pet[3] = 2;
									pet[4] = record.get(AVATAR_PETS.STRINGID);
									pet[5] = record.get(AVATAR_PETS.MOTTO);
									pet[6] = null;
									pet[7] = record.get(AVATAR_PETS.OWNERID);
								});
						avatars.add(pet);
					}
					// do the same for npc
					if (!ctx.select().from(AI).where(AI.AVATAR_ID.eq(aid)).fetch().isEmpty()) {
						ctx.select()
								.from(AI)
								.where(AI.AVATAR_ID.eq(aid))
								.fetch()
								.forEach(record -> {
									npc[0] = null;
									npc[1] = 1;
									npc[2] = record.get(AI.MOTTO);
									npc[3] = record.get(AI.FIRSTNAME);
									npc[4] = record.get(AI.HEADPOSTFIX);
									npc[5] = record.get(AI.THUMBPOSTFIX);
									npc[11] = record.get(AI.LASTNAME);
									npc[7] = record.get(AI.AVATAR_ID);
									npc[8] = record.get(AI.SNAPSHOTPOSTFIX);

								});
						avatars.add(npc);
					}
				}
				return avatars;
			}
			catch (SQLException e) {
				e.printStackTrace();
			}
			return new ArrayList<>();

		}

	public static ArrayList<Object> myAvatars(Object[] avi, Object[] pet, Object[] npc, int uid, String aid) {
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ArrayList<Object> recordSet = new ArrayList<>();
			Object[] db = new Object[8];
			db[0] = "block_blocked_avatar_id";
			db[1] = "avatar_name_instance";
			db[2] = "avatar_fname";
			db[3] = "avatar_type";
			db[4] = "avatar_id";
			db[5] = "avatar_desc";
			db[6] = "avatar_lname";
			db[7] = "avatar_owner_id";
			recordSet.add(db);
			ctx.select()
					.from(AVATARS)
					.where(AVATARS.OWNER_ID.eq(UInteger.valueOf(uid)))
					.fetch()
					.forEach(record -> {
						avi[0] = "null";
						avi[1] = record.get(AVATARS.NAMEINSTANCE);
						avi[2] = record.get(AVATARS.FIRSTNAME);
						avi[3] = 1;
						avi[4] = record.get(AVATARS.AVATAR_ID);
						avi[5] = "";
						avi[6] = record.get(AVATARS.LASTNAME);
						avi[7] = record.get(AVATARS.OWNER_ID);
					});
			// fill pet array
			ctx.select()
					.from(AVATAR_PETS)
					.where(AVATAR_PETS.OWNERID.eq(aid))
					.fetch()
					.forEach(record -> {
						pet[0] = "null";
						pet[1] = "null";
						pet[2] = record.get(AVATAR_PETS.NAME);
						pet[3] = 2;
						pet[4] = record.get(AVATAR_PETS.STRINGID);
						pet[5] = record.get(AVATAR_PETS.MOTTO);
						pet[6] = "null";
						pet[7] = record.get(AVATAR_PETS.OWNERID);
					});
			// fill npc array
			ctx.select()
					.from(AI)
					.where(AI.OWNERID.eq(aid))
					.fetch()
					.forEach(record -> {
						npc[0] = "null";
						npc[1] = 1;
						npc[2] = record.get(AI.FIRSTNAME);
						npc[3] = 3;
						npc[4] = record.get(AI.AVATAR_ID);
						npc[5] = record.get(AI.MOTTO);
						npc[6] = record.get(AI.LASTNAME);
						npc[7] = record.get(AI.OWNERID);
								recordSet.add(npc);
							}
					);

			recordSet.add(avi);
			recordSet.add(pet);
			return recordSet;

		}
		catch (SQLException e) {
			e.printStackTrace();
		}

		return new ArrayList<>();
	}

	public static void addArtifact(String aid, String artifactId, String visible, double ttl) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			LocalDateTime dateTime = LocalDateTime.now().plusSeconds((long) ttl);
			ctx.insertInto(AVATAR_ARTIFACTS, AVATAR_ARTIFACTS.AVATAR_ID, AVATAR_ARTIFACTS.ARTIFACT_KEY, AVATAR_ARTIFACTS.ARTIFACT_VISIBLE, AVATAR_ARTIFACTS.ARTIFACT_EXPIRES)
					.values(aid, artifactId, visible, dateTime)
					.execute();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static boolean removeArtifact(String aid, String artifactId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			if (!ctx.select().from(AVATAR_ARTIFACTS).where(AVATAR_ARTIFACTS.ARTIFACT_KEY.eq(artifactId)).and(AVATAR_ARTIFACTS.AVATAR_ID.eq(aid)).fetch().isEmpty()) {
				ctx.delete(AVATAR_ARTIFACTS)
						.where(AVATAR_ARTIFACTS.ARTIFACT_KEY.eq(artifactId)).and(AVATAR_ARTIFACTS.AVATAR_ID.eq(aid))
						.execute();
				return true;
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
	public static Object[] getArtifacts(String aid) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ArrayList<Object> artifacts = new ArrayList<>();
			ObjectMap<Object,Object> amf = new ObjectMap<>();
			Object[] artifact = new Object[4];
			String prevKey = null;
			final LocalDateTime[] time = {null};
			ctx.select()
					.from(AVATAR_ARTIFACTS)
					.where(AVATAR_ARTIFACTS.AVATAR_ID.eq(aid))
					.fetch()
					.forEach(record -> {
						artifact[0] = record.get(AVATAR_ARTIFACTS.ARTIFACT_KEY);
						artifact[1] = record.get(AVATAR_ARTIFACTS.ARTIFACT_VISIBLE);
						time[0] = record.get(AVATAR_ARTIFACTS.ARTIFACT_EXPIRES);
                        Timestamp timestamp = Timestamp.valueOf(time[0]);
						Date date = new Date(timestamp.getTime());
						artifact[2] = date;
						artifact[3] = record.get(AVATAR_ARTIFACTS.AVATAR_ID);
					});
			amf.put("artifact_key", artifact[0]);
			amf.put("artifact_visible", artifact[1]);
			amf.put("artifact_expires", artifact[2]);
			amf.put("artifact_avatar_id", artifact[3]);
			artifacts.add(amf);
			return artifacts.toArray();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return new Object[0];
	}

	public static String getPetMemory(String petId) {

		try(Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			Record record = ctx.select().from(AVATAR_PETS).where(AVATAR_PETS.MEMORYSTRING.eq(petId)).fetchOne();
			if (record != null) {
				return record.toString();
			}
			else {
				return "";
			}
		}
		catch (SQLException e) {
			e.printStackTrace();

		}
		return null;
	}

	public static Object getMyAvatarXPLevels(String aid) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ArrayList<Object> xpLevels = new ArrayList<>();

			//utilize the AvatarXP class
			ctx.select()
					.from(XP)
					.where(XP.AVATAR_ID.eq(aid))
					.fetch()
					.forEach(record -> {
						xpLevels.add(
						new AvatarXP(
                                String.valueOf(record.get(XP.ID)),
								record.get(XP.LEVEL),
								record.get(XP.AVATAR_ID),
								record.get(XP.XP_),
                                String.valueOf(record.get(XP.XPLEVELTYPE)),
								record.get(XP.LEVEL)
						)
						);
					});
			return xpLevels.toArray();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return new Object[0];
	}

	public static ArrayList<ItemDetails> getIemDetails(Object[] objects) {
		String tag = (String) objects[0];
		Avatars avatar = (Avatars) objects[1];
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			//     $items = avatarItems::where('user_id',  session('user'))->join('items', 'items.model_id', '=', 'avatar_items.model_id')->where('items.model_tags', 'like', '%'.$tag.'%')->get();
			ArrayList<Item> items = new ArrayList<>();
			ArrayList<Model> models = new ArrayList<>();
			ArrayList<ItemDetails> itemDetails = new ArrayList<>();
			ArrayList<Object> tmp = new ArrayList<>();
			 ctx.select()
					.from(AVATAR_ITEMS)
					.join(ITEMS)
					.on(ITEMS.MODEL_ID.eq(AVATAR_ITEMS.MODEL_ID))
					.where(AVATAR_ITEMS.USER_ID.eq(UInteger.valueOf(avatar.getOwner_id())))
					.and(ITEMS.MODEL_TAGS.like("%" + tag + "%"))
					.fetch()
					.forEach(record -> {
						itemDetails.add(new ItemDetails(
								new Model(
										record.get(ITEMS.MODEL_TAGS),
										record.get(ITEMS.MODEL_ICON),
										record.get(ITEMS.MODEL_DESC),
										record.get(ITEMS.MODEL_ALLOWEDCOUNT),
										"C", // editControl
										null, // gameId
										"C", // accessControl
										Boolean.parseBoolean(String.valueOf(record.get(ITEMS.MODEL_PREMIUM_ONLY))),
										null, // xml
										"item",
										record.get(ITEMS.MODEL_PRICE_TOKENS),
										String.valueOf(record.get(ITEMS.MODEL_CID)),
										String.valueOf(record.get(ITEMS.MODEL_ID)),
										"B", // category
										record.get(ITEMS.MODEL_SOURCE),
										record.get(ITEMS.MODEL_DETAILS),
										null, // xpLevelScriptId
										"6", // xpLevelTypeId
										record.get(ITEMS.MODEL_PRICE_GOLD),
										"C",
										record.get(ITEMS.MODEL_MIN_XPLEVEL),
										false, // destroyOnly
										false, // voucher
										record.get(ITEMS.MODEL_PRICE_TOKENS),
										false, // defaultEmote
										false, // stackable
										false // NPC
								),
						new Item(
                                String.valueOf(record.get(AVATAR_ITEMS.SPACE_ID)),
								record.get(AVATAR_ITEMS.PRICETOKENS),
								record.get(AVATAR_ITEMS.ITEM_LAST_PURCHASED_AMOUNT),
								record.get(AVATAR_ITEMS.ITEM_LAST_PURCHASED_TOKENS),
								record.get(AVATAR_ITEMS.ITEM_CONFIG),
								record.get(AVATAR_ITEMS.MOVE),
								record.get(AVATAR_ITEMS.ITEM_COUNT),
								record.get(AVATAR_ITEMS.PRICE),
								record.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR),
								record.get(AVATAR_ITEMS.ACCESS),
								record.get(AVATAR_ITEMS.ITEM_ID),
								(record.get(AVATAR_ITEMS.ITEM_PURCHASED_WITH_TOKENS) == null) ? Byte.valueOf("0") : record.get(AVATAR_ITEMS.ITEM_PURCHASED_WITH_TOKENS),
                                String.valueOf(record.get(AVATAR_ITEMS.MODEL_ID)),
								record.get(AVATAR_ITEMS.GIFTOPENDATE),
                                String.valueOf(record.get(AVATAR_ITEMS.GIFTWRAPMODEL_ID)),
                                String.valueOf(record.get(AVATAR_ITEMS.USER_ID)),
								record.get(AVATAR_ITEMS.FORSALE),
								record.get(AVATAR_ITEMS.EDIT),
								false, // widgetPersistence
								record.get(AVATAR_ITEMS.ICONPOSTFIX)
						)));



//						itemDetails.add(new ItemDetails(models, items));
					});
			return itemDetails;
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static void updateAvatarConfig(String aid, String config) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			if (!ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(aid)).fetch().isEmpty()) {
				ctx.update(AVATARS)
						.set(AVATARS.CONFIG, config)
						.where(AVATARS.AVATAR_ID.eq(aid))
						.execute();
			}
			else if (!ctx.select().from(AI).where(AI.AVATAR_ID.eq(aid)).fetch().isEmpty()) {
				ctx.update(AI)
						.set(AI.CONFIGSTRING, config)
						.where(AI.AVATAR_ID.eq(aid))
						.execute();
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private ISharedObject initSharedObject(IScope scope, String name, boolean persistent) throws Exception {

		ISharedObject so = null;

		if (so == null) {
			createSharedObject(scope, name, persistent);
			so = this.getSharedObject(scope, name, persistent);
			if (so == null) throw new Exception("SharedObject was not created");

		}

		if (!so.isAcquired())
			so.acquire();


		return so;
	}

	public void getAvatarsFromID(IScope roomScope, String aid, int uid) {
		Avatars avi = getAvatar(aid, uid);
		createSharedObject(roomScope, "Avatar." + aid, false);
		ISharedObject avatar = getSharedObject(roomScope, "Avatar." + aid, false);
		try
		{
			avatar.acquire();
			avatar.addSharedObjectListener(new avatarListener());
			ArrayList<ObjectMap<Object, Object>> xpLevels = new ArrayList<>();
			ArrayList<Map<String, Object>> actionList = new ArrayList<>();
			boolean isStaff = false;
			boolean isOfficer = false;
			boolean isOwner = false;
			boolean isMember = false;
			boolean isContributor = false;
			boolean canAccess = false;

			ObjectMap<String, Boolean> permissions1 = getUserPermissions(uid);
			for (Map.Entry<String, Boolean> entry : permissions1.entrySet()) {
				if (entry.getKey().contains(GUI_STAFF) || entry.getKey().contains(SPACE_ADMIN)) {
					isStaff = true;
					canAccess = true;
				}
				if (entry.getKey().contains(GUI_HAS_VIP_PERMISSIONS)) {
					canAccess = true;
				}
			}
			SpacesDaoImpl sdi = new SpacesDaoImpl();
			Spaces space = SpacesDaoImpl.selectById(Integer.parseInt(roomScope.getName()));
			String accessControl = space.getAccessControl();
			if (space.getOwner_id() == uid) {
				isOwner = true;
				canAccess = true;
			}
			if (SpacesDaoImpl.isOfficer(aid, Integer.parseInt(String.valueOf(space.getId())))) {
				isOfficer = true;
				canAccess = true;
			}
			if (SpacesDaoImpl.isMember(aid, Integer.parseInt(String.valueOf(space.getId())))) {
				isMember = true;
				canAccess = true;
			}
			if (SpacesDaoImpl.isContributor(aid, Integer.parseInt(String.valueOf(space.getId())))) {
				isContributor = true;
				canAccess = true;
			}
			if (accessControl.equals("O") && !canAccess) {
				canAccess = true;
			}

//					setActions(actionList, resultSet2, aid);
//					if (!avatar.isAcquired())
//						avatar.acquire();
//					avatar.addSharedObjectListener(new avatarListener());
//
//					String[] permissions = resultSet.getNString("permissionId").split(", ");
//					ObjectMap<Object, Object> permission = new ObjectMap<>();
//
//					for (String s : permissions) {
//						permission.put(s, true);
//					}
			avatar.beginUpdate();
			avatar.setAttribute("speedScale", 1);
			avatar.setAttribute("cid", avi.getCid());
			avatar.setAttribute("uid", avi.getOwner_id());
			sharedAttrs(avi, avatar);
			avatar.setAttribute("lastName", avi.getLastName());
			avatar.setAttribute("nameInstance", avi.getNameInstance());
			avatar.setAttribute("bio", "sample string"); //NO LONGER USED IN NEWER VERSIONS
			avatar.setAttribute("gold", avi.getGoldBalance());
			avatar.setAttribute("tokens", avi.getTokenBalance());

			//ROLES
			if (!isOfficer && !isMember && !isOwner && !isContributor && !isStaff && canAccess) {
				avatar.setAttribute("roleEdit", false); //
				avatar.setAttribute("roleDesc", "Guest");
				avatar.setAttribute("roleOfficer", false);
				avatar.setAttribute("roleAccess", true);
			} else if (!isOfficer && isMember && !isOwner && !isContributor && !isStaff) {
				avatar.setAttribute("roleEdit", false); //
				avatar.setAttribute("roleDesc", "Member");
				avatar.setAttribute("roleOfficer", false);
				avatar.setAttribute("roleAccess", true);
			} else if (!isOfficer && isMember && !isOwner && isContributor && !isStaff) {
				avatar.setAttribute("roleEdit", true); //
				avatar.setAttribute("roleDesc", "Contributor");
				avatar.setAttribute("roleOfficer", false);
				avatar.setAttribute("roleAccess", true);
			} else if (isOfficer && !isOwner && !isContributor || isStaff && !isOwner) {
				avatar.setAttribute("roleEdit", true); //
				avatar.setAttribute("roleDesc", "Officer");
				avatar.setAttribute("roleOfficer", true);
				avatar.setAttribute("roleAccess", true);
			} else if (isOwner) {
				avatar.setAttribute("roleEdit", true); //
				avatar.setAttribute("roleDesc", "Owner");
				avatar.setAttribute("roleOfficer", true);
				avatar.setAttribute("roleAccess", true);
			} else {
				avatar.setAttribute("roleEdit", false); //
				avatar.setAttribute("roleDesc", "Guest");
				avatar.setAttribute("roleOfficer", false);
				avatar.setAttribute("roleAccess", false);
			}

			avatar.setAttribute("cp", avi.getCp());
			avatar.setAttribute("cplevel", avi.getCplevel());
			avatar.setAttribute("selectedCPThemeKey", avi.getSelectedCPThemeKey());
			avatar.setAttribute("hasAuthenticator", false);
			avatar.setAttribute("overrideCPRankMinCL", avi.getOverrideCPRankMinCL());
			avatar.setAttribute("permissions", avi.getPermissions());
			avatar.setAttribute("bonus", avi.getBonus());
			avatar.setAttribute("bonusCapped", false);
			//presence > Avatar.as
					avatar.setAttribute("location", 1); // 0 for world, 1 for lwc (local?)
//					avatar.setAttribute("guest", false);

			avatar.setAttribute("joinDate", avi.getJoinDate());

			//TODO
			avatar.setAttribute("profileDataTexts", null);
			avatar.setAttribute("profileDataFields", null);

			avatar.setAttribute("config", avi.getConfig());
			avatar.setAttribute("xpLevels", avi.getXpLevels());
			avatar.setAttribute("bounds", "NaN,NaN,NaN,NaN,NaN,NaN");
			if (avi.getOwner_id() == 1) {
				avatar.setAttribute("speechBubble", 0xFF0000);
			} else if (avi.getOwner_id() == 15) {
				avatar.setAttribute("speechBubble", 0x8300E0);
			} else
				avatar.setAttribute("speechBubble", 0);

			avatar.setAttribute("alertFilter", 1);
			avatar.setAttribute("angle", null);
			avatar.setAttribute("widget", "");
			avatar.setAttribute("animation", "Idle");
			avatar.setAttribute("animationState", "stopped");
			avatar.setAttribute("item", "");
			avatar.setAttribute("widgetIcon", "");

			avatar.setAttribute("dirtySnapshot", false);
			avatar.setAttribute("dnd", false);
			avatar.setAttribute("afk", false);
			avatar.setAttribute("model", "avatars/body/base/unisex/avatar.xml");
			avatar.setAttribute("blocking", true);
			avatar.setAttribute("gridActive", true);
			avatar.setAttribute("pos", null);
			avatar.setAttribute("speed", 20);
			avatar.setAttribute("xpLevels", avi.getXpLevels());
			actionList = getAvatarActions(aid);
			avatar.setAttribute("actions", actionList);
//			setBonusAttributes(avatar);
			getAllAttributes(actionList, avatar);
			avatar.endUpdate();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	static void sharedAttrs(Avatars avi, ISharedObject avatar) {
		avatar.setAttribute("headPostfix", avi.getHeadPostfix());
		avatar.setAttribute("thumbPostfix", avi.getHeadPostfix());
		avatar.setAttribute("snapshotPostfix", avi.getSnapshotPostfix());
		avatar.setAttribute("avatarId", avi.getAvatar_id());
		avatar.setAttribute("firstName", avi.getFirstName());
		avatar.setAttribute("name", avi.getFirstName());
	}

	private Avatars getAvatar(String aid, int uid) {
		Avatars avatar = new Avatars();
		try(Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.select().from(AVATARS, USERS, USER_GROUPS)
    .where(AVATARS.AVATAR_ID.eq(aid))
    .and(USERS.ID.eq(UInteger.valueOf(uid)))
    .and(USER_GROUPS.ID.eq(USERS.PRIMARYGROUPID.cast(ULong.class)))
    .fetch().forEach(record -> {
        avatar.setAvatar_id(record.get(AVATARS.AVATAR_ID));
        avatar.setOwner_id(Integer.parseInt(String.valueOf(record.get(USERS.ID))));
        avatar.setFirstName(record.get(AVATARS.FIRSTNAME));
        avatar.setLastName((record.get(AVATARS.LASTNAME).isEmpty()) ? "" : record.get(AVATARS.LASTNAME));
        avatar.setConfig(record.get(AVATARS.CONFIG));
        avatar.setHeadPostfix(record.get(AVATARS.HEADPOSTFIX));
        avatar.setSnapshotPostfix(record.get(AVATARS.SNAPSHOTPOSTFIX));
        avatar.setThumbUrl(record.get(AVATARS.THUMBURL));
        avatar.setHomeSpaceId(record.get(AVATARS.HOMESPACEID));
        avatar.setConfig(record.get(AVATARS.CONFIG));
        avatar.setGoldBalance(record.get(USERS.GOLDBALANCE));
        avatar.setTokenBalance(record.get(USERS.TOKENBALANCE));
        avatar.setCp(Math.toIntExact(record.get(USERS.CITIZENPOINTS)));
        avatar.setCplevel(record.get(USERS.CITIZENLEVEL));
        avatar.setJoinDate(Timestamp.valueOf(record.get(AVATARS.CREATED_AT)));
        avatar.setConfig(record.get(AVATARS.CONFIG));
        avatar.setBonus(record.get(AVATARS.BONUS));
        avatar.setOverrideCPRankMinCL(record.get(AVATARS.OVERRIDECPRANKMINCL));
        avatar.setSpeechBubble(0);
        avatar.setAlertFilter(1);
        avatar.setHeadPostfix(record.get(AVATARS.HEADPOSTFIX));
        avatar.setDnd(false);
        avatar.setAfk(false);
        avatar.setModel("avatars/body/base/unisex/avatar.xml");
        avatar.setCid(record.get(AVATARS.CID));
        avatar.setSnapshotPostfix(record.get(AVATARS.SNAPSHOTPOSTFIX));
        avatar.setThumbPostfix(record.get(AVATARS.HEADPOSTFIX));
        avatar.setSelectedCPThemeKey(record.get(AVATARS.SELECTEDCPTHEMEKEY));
        avatar.setOverrideCPRankMinCL(record.get(AVATARS.OVERRIDECPRANKMINCL));

    		});
			avatar.setXpLevels(setXPLevels(aid));
// Permissions
			ObjectMap<String, Boolean> permissions = getUserPermissions(uid);
			avatar.setPermissions(permissions);
		}
		catch (SQLException e)
		{
			throw new RuntimeException(e);
		}
		return avatar;
	}

	private ArrayList<ObjectMap<Object, Object>> setXPLevels(String aid) {
		ArrayList<ObjectMap<Object, Object>> xpLevels = new ArrayList<>();
		try(Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.select()
					.from(XP)
					.where(XP.AVATAR_ID.eq(aid))
					.fetch()
					.forEach(record -> {
						ObjectMap<Object, Object> xpLevel = new ObjectMap<>();
						xpLevel.put("level", record.get(XP.LEVEL));
						xpLevel.put("xp", record.get(XP.XP_));
						xpLevel.put("xpleveltype", record.get(XP.XPLEVELTYPE));
						xpLevel.put("cap", record.get(XP.CAP));
						xpLevel.put("updates", record.get(XP.UPDATES));
						xpLevels.add(xpLevel);
					});
		}
		catch (SQLException e)
		{
			throw new RuntimeException(e);
		}
		return xpLevels;
	}


	private void setBonusAttributes(ISharedObject avatar) {
		String bonus = String.valueOf(avatar.getAttribute("bonus"));
		String[] bonusArray = bonus.split(",");
		for (String bonusAttribute : bonusArray) {
			if (bonusAttribute.contains("+")) {
				// split the attribute at the +
                ActionHandler.tagSplit(avatar, bonusAttribute);
            }
		}
	}

	public static void getAllAttributes(ArrayList<Map<String, Object>> actionList, ISharedObject avatar) {
		// get attributes for item
		// get all items in actionList
		// get all attributes for each item
		String bonus = String.valueOf(avatar.getAttribute("bonus"));
		String[] bonusArray = bonus.split(",");
		for (String bonusAttribute : bonusArray) {
			if (bonusAttribute.contains("+")) {
				// split the attribute at the +
				String[] tag = bonusAttribute.split("\\+");

				if (avatar.getAttribute(tag[0]) != null)
					avatar.setAttribute(tag[0], Integer.parseInt(String.valueOf(avatar.getAttribute(tag[0]))) + Integer.parseInt(tag[1]));
				else
					avatar.setAttribute(tag[0], Integer.parseInt(tag[1]));
				avatar.setDirty(tag[0]);
			}
		}
		for (Map<String, Object> action : actionList) {

			if (action.get("data") != null) {
				ObjectMap<Object, Object> dataList = (ObjectMap<Object, Object>) action.get("data");
				String attributes = String.valueOf(dataList.get("attributes"));
				String attributesSecondary = String.valueOf(dataList.get("attributesSecondary"));

				String[] attributesArray = attributes.split(",");
				String[] attributesSecondaryArray = attributesSecondary.split(",");


				for (String attribute : attributesArray) {
					if (attribute.contains("+")) {
						// split the attribute at the +
                        ActionHandler.tagSplit(avatar, attribute);
                    }

				}
				for (String attribute : attributesSecondaryArray) {
					if (attribute.contains("+")) {
						// split the attribute at the +
                        ActionHandler.tagSplit(avatar, attribute);
                    }
				}

			}
		}
	}

	public void getSnapshotDatabyID(IScope roomScope, String aid) {
		Connection connection = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		ISharedObject avatar = getSharedObject(roomScope, "Avatar." + aid);
		try {
			connection = ConnectionConfiguration.getConnection();
			if (isNPCAvatar(aid))
				preparedStatement = connection.prepareStatement("SELECT headPostfix, snapshotPostfix, configString FROM ai WHERE avatar_id= ?");
			else
				preparedStatement = connection.prepareStatement("SELECT headPostfix, snapshotPostfix, config FROM avatars WHERE avatar_id= ?");
			preparedStatement.setString(1, aid);
			resultSet = preparedStatement.executeQuery();
			while (resultSet.next()) {
				if (!avatar.isAcquired())
					avatar.acquire();
				avatar.beginUpdate();
				avatar.setAttribute("headPostfix", resultSet.getString("headPostfix"));
				avatar.setAttribute("thumbPostfix", resultSet.getString("headPostfix"));
				avatar.setAttribute("snapshotPostfix", resultSet.getString("snapshotPostfix"));
				avatar.setAttribute("config", (isNPCAvatar(aid)) ? resultSet.getNString("configString") : resultSet.getNString("config"));
				avatar.endUpdate();
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (resultSet != null) {
				try {
					resultSet.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			ItemsDaoImpl.close(connection, preparedStatement);
		}
	}


//	private final ISharedObjectListener avatarListener = new ISharedObjectListener() {

	/*
	 * (non-Javadoc)
	 * @see org.red5.server.api.so.ISharedObjectListener#onSharedObjectConnect(org.red5.server.api.so.ISharedObjectBase)
	 */



	/*
	 * (non-Javadoc)
	 * @see org.red5.server.api.so.ISharedObjectListener#onSharedObjectDisconnect(org.red5.server.api.so.ISharedObjectBase)
	 */


	/*
	 * (non-Javadoc)
	 * @see org.red5.server.api.so.ISharedObjectListener#onSharedObjectUpdate(org.red5.server.api.so.ISharedObjectBase, java.lang.String, java.lang.Object)
	 */
//		@Override
//		public void onSharedObjectUpdate(ISharedObjectBase so, String key, Object value) {
//			log.info("Shared object {} property {} is updated to {}", so.toString(), key, value);
//			//grab the avatar id
////			int aid = Integer.parseInt(so.toString().split("\\.")[1]);

////			if (avatars != null)
////			{
////			avatar.setDirty(key);
//			if (!avatars.isAcquired())
//				avatars.acquire();
//			avatars.setDirty(aid);
////				avatars.release();
////				avatar.setAttribute(key, value);
//
////			}
//
//
//		}


	public int getUserIdByAid(String aid) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			//fetch one
			return Integer.parseInt(String.valueOf(Objects.requireNonNull(ctx.select(USERS.ID).from(USERS).where(USERS.DEFAULTAVATAR.eq(aid)).fetchOne()).get(USERS.ID)));


		} catch (SQLException e) {
			e.printStackTrace();
		}
		return -1;
	}

	public ArrayList<Map<String, Object>> getAvatarActions(String aid) {


		ArrayList<Map<String, Object>> actionList = new ArrayList<>();
		Connection connection = null;
		PreparedStatement preparedStatement = null;
		PreparedStatement preparedStatement2 = null;
		ResultSet resultSet2 = null;
		ResultSet resultSet = null;

		try {
			connection = ConnectionConfiguration.getConnection();
			// first check if aid is avatar or npc
			if(isNPCAvatar(aid))
			{
				preparedStatement = connection.prepareStatement("SELECT * FROM ai, items, avatar_items, scripts, ai_wearing WHERE ai.avatar_id=? AND ai_wearing.avatar_id=ai.avatar_id AND ai_wearing.item_id =avatar_items.item_id AND items.model_id=avatar_items.model_id AND scripts.path = items.use_path;");
				preparedStatement.setString(1, aid);
				resultSet = preparedStatement.executeQuery();
				setActions(actionList, resultSet, aid);
			} else {

				preparedStatement2 = connection.prepareStatement("SELECT * FROM avatars, users, items, avatar_items, scripts, user_groups, avatar_wearing WHERE avatars.avatar_id=? AND users.id=?  AND avatar_wearing.avatar_id=avatars.avatar_id AND avatar_wearing.item_id =avatar_items.item_id AND items.model_id=avatar_items.model_id AND scripts.path = items.use_path AND user_groups.id = users.primaryGroupId;");
				preparedStatement2.setString(1, aid);
				preparedStatement2.setInt(2, getUserIdByAid(aid));
				resultSet2 = preparedStatement2.executeQuery();
				setActions(actionList, resultSet2, aid);
			}
			// convert above to jooq
//			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
//			ctx.select().from(AVATARS, USERS, ITEMS, AVATAR_ITEMS, SCRIPTS, USER_GROUPS, AVATAR_WEARING).where(AVATARS.AVATAR_ID.eq(aid).and(USERS.ID.eq(UInteger.valueOf(getUserIdByAid(aid))).and(AVATAR_WEARING.AVATAR_ID.eq(AVATARS.AVATAR_ID).and(AVATAR_WEARING.ITEM_ID.eq(AVATAR_ITEMS.ITEM_ID)).and(ITEMS.MODEL_ID.eq(AVATAR_ITEMS.MODEL_ID)).and(SCRIPTS.PATH.eq(ITEMS.USE_PATH)).and(USER_GROUPS.ID.eq(ULong.valueOf(BigInteger.valueOf(Long.parseLong(String.valueOf(USERS.PRIMARYGROUPID))))))))).fetch().forEach(record -> {
//				ObjectMap<Object, Object> data = new ObjectMap<>();
//				ItemsDaoImpl.setDataActionMap(record, data, aid, null, null, null);
//				ObjectMap<Object, Object> actions = new ObjectMap<>();
//				ItemsDaoImpl.setActionMap(record, data, actions, true);
//				actionList.add(actions);
//			});
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (resultSet2 != null) {
				try {
					resultSet2.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			ItemsDaoImpl.close(connection, preparedStatement2);
		}
		return actionList;
	}

	public void setPet(int aid) {
//		try(Connection connection = ConnectionConfiguration.getConnection()) {
//			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
//			ctx.select().from(USERS,USER_GROUPS).where(USERS.ID.eq(UInteger.valueOf(uid))).fetch().forEach(record ->
//			{
//
//			}
//			);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
	}

	public Avatars getAvatarInfo(String aid) {
		Connection connection = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		Avatars avatar = new Avatars();


		try {
			connection = ConnectionConfiguration.getConnection();
			preparedStatement = connection.prepareStatement("SELECT * FROM avatars WHERE avatars.avatar_id=? ");
			preparedStatement.setString(1, aid);
			resultSet = preparedStatement.executeQuery();
			while (resultSet.next()) {
				avatar.setAvatar_id(resultSet.getString("avatar_id"));
				avatar.setFirstName(resultSet.getString("firstName"));
				avatar.setLastName(resultSet.getString("lastName"));
				avatar.setGender(resultSet.getString("gender"));
				avatar.setOwner_id(resultSet.getInt("owner_id"));


			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (resultSet != null) {
				try {
					resultSet.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			ItemsDaoImpl.close(connection, preparedStatement);
		}
		return avatar;
	}

	void setActions(ArrayList<Map<String, Object>> actionList, ResultSet resultSet2, Object aid) throws SQLException {
		while (resultSet2.next()) {
			Map<String, Object> data = new ObjectMap<>();
			ItemsDaoImpl.setDataActionMap(resultSet2, data, aid, null, null, null);

			Map<String, Object> actions = new ObjectMap<>();
			ItemsDaoImpl.setActionMap(resultSet2, data, actions, true, resultSet2.getString("OnFnc") );
			actionList.add(actions);

		}
	}

	public ObjectMap<Object, Object> getUserPermission(int uid) {
		Connection connection = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		ObjectMap<Object, Object> permission = new ObjectMap<>();

		try {
			connection = ConnectionConfiguration.getConnection();
			preparedStatement = connection.prepareStatement("SELECT * FROM users, user_groups WHERE users.id=? AND user_groups.id = users.primaryGroupId;");
			preparedStatement.setInt(1, uid);
			resultSet = preparedStatement.executeQuery();
			while (resultSet.next()) {
				permission.put(resultSet.getNString("permissionId"), true);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (resultSet != null) {
				try {
					resultSet.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			ItemsDaoImpl.close(connection, preparedStatement);
		}
		return permission;
	}

//	public void updateAvi(String space, String key, Object value, String aid)
//	{
//		Connection connection = null;
//		PreparedStatement preparedStatement = null;
//
//		try {
//			connection = ConnectionConfiguration.getConnection();
//			switch (key) {
//				case "pos":
//					preparedStatement = connection.prepareStatement("UPDATE onlineUsers SET avatar_items.space_x=?, avatar_items.space_y=?, avatar_items.space_z=? WHERE avatar_items.item_id=?");
//					Map<String, Double> pos = (Map<String, Double>) value;
//					preparedStatement.setObject(1, pos.get("x"), Types.DOUBLE);
//					preparedStatement.setObject(2, pos.get("y"), Types.DOUBLE);
//					preparedStatement.setObject(3, pos.get("z"), Types.DOUBLE);
//					preparedStatement.setString(4, itemID);
//					preparedStatement.executeUpdate();
//
//
//		}
//	}

	public ObjectMap<String, Boolean> getUserPermissions(int uid) {

		ObjectMap<String, Boolean> permissions = new ObjectMap<>();

		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.select().from(Tables.USERS, Tables.USER_GROUPS).where(Tables.USERS.ID.eq(UInteger.valueOf(uid))).fetch().forEach(record ->
			{
//				.and(USERS.PRIMARYGROUPID.eq(Integer.valueOf(String.valueOf(USER_GROUPS.ID))))
				ctx.select().from(Tables.USERS, Tables.USER_GROUPS).where(Tables.USER_GROUPS.ID.eq(ULong.valueOf(Integer.parseInt(String.valueOf(record.get(Tables.USERS.PRIMARYGROUPID)))))).fetch().forEach(record2 ->
				{
//				log.info("record: {} " , record);
					//get query time took
					String[] permission = String.valueOf(record2.get(Tables.USER_GROUPS.PERMISSIONID)).split(",");
					for (String p : permission) {
						//make sure p doesn't have any spaces
						p = p.trim();
						permissions.put(p, true);

					}

//					permissions.add();

//					permissions.put( record2.get(USER_GROUPS.PERMISSIONID), true);
				});
			});
		} catch (Exception e) {
			e.printStackTrace();

		}

		return permissions;
	}


	public boolean isAvatar(Object avatarId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(String.valueOf(avatarId))).fetch().size() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public boolean isNPCAvatar(Object avatarId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.select().from(AI).where(AI.AVATAR_ID.eq(String.valueOf(avatarId))).fetch().size() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public void saveAvatarDescription(Object avatarId, Object name, Object description) {
	}

	public void updateCPSettings(String aid, Object themeKey, Object overrideRankMinCL) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.update(AVATARS).set(AVATARS.SELECTEDCPTHEMEKEY, String.valueOf(themeKey)).set(AVATARS.OVERRIDECPRANKMINCL, String.valueOf(overrideRankMinCL)).where(AVATARS.AVATAR_ID.eq(aid)).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

	public String getAvatarPetId(int userId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			if (ctx.fetchExists(AVATAR_PETS, AVATAR_PETS.OWNERID.eq(String.valueOf(userId)))) {
				return ctx.select(AVATAR_PETS.STRINGID).from(AVATAR_PETS).where(AVATAR_PETS.OWNERID.eq(String.valueOf(userId))).fetchOne().get(AVATAR_PETS.STRINGID);
			}
		} catch (SQLException e) {
			return "";

		}

		return "";
	}

	public void updateBonusString(IScope roomScope, String avatarId, ObjectMap<Object, Object> bonusString) {
		//get current bonus string
		ISharedObject avatar = getSharedObject(roomScope, "Avatar." + avatarId);

		String bonus = String.valueOf(avatar.getAttribute("bonus"));

		// split it into a map
		ObjectMap<String, String> bonusAviString = new ObjectMap<>();
		if (!bonus.isEmpty()) {
			String[] bonusArray = bonus.split(",");
			for (String s : bonusArray) {
				String[] bonusSplit = s.split("\\+");
				bonusAviString.put(bonusSplit[0], bonusSplit[1]);
			}
		}

		StringBuilder newBonus = new StringBuilder();
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);


//		if (!avatar.getAttribute("bonus").toString().isEmpty())
//		{
			//get keys and values of bonus String
			//TODO  this logic is flawed fix it
			bonusString.keySet().forEach(key ->
			{
				//
				bonusString.replace(key, Math.round(Double.parseDouble(String.valueOf(bonusString.get(key)))));
				//find attribute on avatar
				if (avatar.getAttribute(String.valueOf(key)) != null) {
					//update attribute
					avatar.setAttribute(String.valueOf(key), Math.round(Double.parseDouble(String.valueOf(bonusString.get(key))) + Double.parseDouble(String.valueOf(avatar.getAttribute(String.valueOf(key))))));
					avatar.setDirty(String.valueOf(key));
					//make a string like "key+value"

//					newBonus.append(key).append("+").append(Math.round(Double.parseDouble(String.valueOf(bonusString.get(key))))).append(",");
//					newBonus.append(key).append("+").append(avatar.getAttribute(String.valueOf(key))).append(",");
				} else {
					//add attribute
					avatar.setAttribute(String.valueOf(key), Math.round(Double.parseDouble(String.valueOf(bonusString.get(key)))));
					avatar.setDirty(String.valueOf(key));
//					newBonus.append(key).append("+").append(Math.round(Double.parseDouble(String.valueOf(bonusString.get(key))))).append(",");

					// add it to the new bonus string if it's not already there
//					if (!newBonus.toString().contains(String.valueOf(key))) {
////						newBonus.append(key).append("+").append(avatar.getAttribute(String.valueOf(key))).append(",");
//					}
					//compare the new bonus string to bonus string
				}
			});

			for (String s : bonusAviString.keySet()) {
				//if the key is not in the new bonus string add it
				if (!newBonus.toString().contains(s))
					newBonus.append(s).append("+").append(bonusAviString.get(s)).append(",");

			}

			// go through the new bonus and add bonusString values to it
			for (String s : newBonus.toString().split(",")) {
				String[] split = s.split("\\+");
				if (split.length > 1) {
					if (bonusString.containsKey(split[0])) {
						bonusString.replace(split[0], Math.round(Double.parseDouble(String.valueOf(bonusString.get(split[0]))) + Double.parseDouble(split[1])));
					} else {
						bonusString.put(split[0], Math.round(Double.parseDouble(split[1])));
					}
				}

			}
			// convert the bonusString to a string
			StringBuilder bonusStringFinal = new StringBuilder();
			bonusString.keySet().forEach(key ->
			{
				bonusStringFinal.append(key).append("+").append(bonusString.get(key)).append(",");
			});


//				}
//			}
			//add new keys to bonus string

			//if there is a comma at the end of the string, remove it
			if (bonusStringFinal.toString().endsWith(",")) {
				bonusStringFinal.deleteCharAt(bonusStringFinal.length() - 1);
			}
////
			avatar.removeAttribute("bonus");
			avatar.setAttribute("bonus", bonusStringFinal.toString());
			avatar.setDirty("bonus");
//			setBonusAttributes( avatar);

			ctx.update(AVATARS).set(AVATARS.BONUS, bonusStringFinal.toString()).where(AVATARS.AVATAR_ID.eq(avatarId)).execute();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public boolean checkGold(int userId, int i) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.select(Tables.USERS.GOLDBALANCE).from(Tables.USERS).where(Tables.USERS.ID.eq(UInteger.valueOf(userId))).fetchOne().get(Tables.USERS.GOLDBALANCE) >= i;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public void resetCP(IScope roomScope, String avatarId) {
		ISharedObject avatar = getSharedObject(roomScope, "Avatar." + avatarId);
		Object userId = getAvatarByIdUint(avatarId, AVATARS.OWNER_ID);
		// get the current bonus string and
		String bonus = String.valueOf(avatar.getAttribute("bonus"));
		// split it into a map
		Map<String, String> bonusString = new HashMap<>();
		if (!bonus.isEmpty()) {
			String[] bonusArray = bonus.split(",");
			for (String s : bonusArray) {
				String[] bonusSplit = s.split("\\+");
				bonusString.put(bonusSplit[0], bonusSplit[1]);
			}
		}
		for (String key : bonusString.keySet()) {
			// set all key values to 0
			avatar.setAttribute(key, 0);
			avatar.setDirty(key);
		}
		avatar.beginUpdate();
		avatar.setAttribute("bonus", "");
		avatar.endUpdate();
//		avatar.setAttribute("bonus", "");
//		avatar.setDirty("bonus");
		Date now = new Date();
		Object[] goldUpdate = new Object[]{HandlerChat.notificationMessage(userId, "balanceUpdate", false, now, "hidden")};

		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.update(AVATARS).set(AVATARS.BONUS, "").where(AVATARS.AVATAR_ID.eq(avatarId)).execute();
			// remove 1000 gold from the user
			ctx.update(Tables.USERS).set(Tables.USERS.GOLDBALANCE, Tables.USERS.GOLDBALANCE.sub(1000)).where(Tables.USERS.ID.eq(UInteger.valueOf(String.valueOf(userId)))).execute();
			invokeOnConnection("onChat", goldUpdate);
		} catch (SQLException e) {
			e.printStackTrace();
		}


	}

	public String createNPCAvatarString(String itemID) {
		String avatarID = null;
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			avatarID = generateRandomString(32);
//			ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.NPC_ID, avatarID).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return avatarID;
	}


	public static Avatars getAvatarById(String avatarId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(avatarId)).fetchOne()).into(Avatars.class);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static ArrayList<Object> getInventory( Object[] params)
	{
		ArrayList<Object> inventoryItemResults = new ArrayList<>();
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			@NotNull Result<Record> result;
            Avatars avi = params[1] != null ? (Avatars) params[1] : null;
			String itemId = params[2].toString();
			result = switch (params[0].toString()) {
				case "itemId" ->
//					//  avatarItems::whereIn('item_id', $item_id)->get();
						ctx.select().from(AVATAR_ITEMS).where(AVATAR_ITEMS.ITEM_ID.in(itemId)).fetch();
				case "emotes" ->
//					// avatarItems::where('user_id',  session('user'))->join('items', 'items.model_id', '=', 'avatar_items.model_id')->where('items.model_tags', 'like','%emote%')->get();
						ctx.select().from(AVATAR_ITEMS).join(ITEMS).on(ITEMS.MODEL_ID.eq(AVATAR_ITEMS.MODEL_ID)).where(ITEMS.MODEL_TAGS.like("%emote%")).and(AVATAR_ITEMS.USER_ID.eq(UInteger.valueOf(avi.getOwner_id()))).and(AVATAR_ITEMS.SPACE_ID.isNull()).fetch();
				case "bubbles" ->
//					//avatarItems::where('user_id', session('user'))->join('items', 'items.model_id', '=', 'avatar_items.model_id')->where('items.model_tags', 'like','%speechbubble%')->get();
						ctx.select().from(AVATAR_ITEMS).join(ITEMS).on(ITEMS.MODEL_ID.eq(AVATAR_ITEMS.MODEL_ID)).where(ITEMS.MODEL_TAGS.like("%speechbubble%")).and(AVATAR_ITEMS.USER_ID.eq(UInteger.valueOf(avi.getOwner_id()))).and(AVATAR_ITEMS.SPACE_ID.isNull()).fetch();
				default ->
						ctx.select().from(AVATAR_ITEMS).join(ITEMS).on(ITEMS.MODEL_ID.eq(AVATAR_ITEMS.MODEL_ID)).where(AVATAR_ITEMS.USER_ID.eq(UInteger.valueOf(avi.getOwner_id()))).and(AVATAR_ITEMS.SPACE_ID.isNull()).fetch();
			};


			//print out result
			for (Record itemsRecord : result)
			{
				inventoryItemResults.add(
				new InventoryItemResult(
						// if
						itemsRecord.get(AVATAR_ITEMS.ITEM_COUNT),
						itemsRecord.get(ITEMS.MODEL_PRICE_TOKENS),
						itemsRecord.get(ITEMS.MODEL_CID),
						itemsRecord.get(ITEMS.MODEL_TAGS),
						itemsRecord.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR) != null ? String.valueOf(getAvatarByIdString(itemsRecord.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR), AVATARS.LASTNAME)) : null,
						0,
						itemsRecord.get(AVATAR_ITEMS.GIFTWRAPMODEL_ID) != null ? ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(itemsRecord.get(AVATAR_ITEMS.GIFTWRAPMODEL_ID))).fetch().into(ItemsRecord.class).get(0).get(AVATAR_ITEMS.ITEM_ICON_POSTFIX) : itemsRecord.get(AVATAR_ITEMS.ITEM_ICON_POSTFIX),
						Boolean.parseBoolean(String.valueOf(itemsRecord.get(AVATAR_ITEMS.LASTPURCHASEDTOKENS))),
						itemsRecord.get(ITEMS.MODEL_SOURCE),
						itemsRecord.get(ITEMS.MODEL_DETAILS),
						itemsRecord.get(ITEMS.MODEL_DESC),
						itemsRecord.get(AVATAR_ITEMS.ITEM_CONFIG),
						itemsRecord.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR),
						false,
						itemsRecord.get(AVATAR_ITEMS.GIFTWRAPMODEL_ID) != null ? ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(itemsRecord.get(AVATAR_ITEMS.GIFTWRAPMODEL_ID))).fetch().into(ItemsRecord.class).get(0).get(ITEMS.MODEL_SOURCE) : null,
						itemsRecord.get(ITEMS.MODEL_MIN_XPLEVEL),
						itemsRecord.get(ITEMS.MODEL_PRICE_GOLD),
						itemsRecord.get(AVATAR_ITEMS.ITEM_ID),
						itemsRecord.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR) != null ? String.valueOf(getAvatarByIdString(itemsRecord.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR), AVATARS.FIRSTNAME)) : null,
						//TODO: value tokens
						itemsRecord.get(ITEMS.MODEL_PRICE_TOKENS),
						String.valueOf(itemsRecord.get(ITEMS.MODEL_ID)),
						//TODO: value gold
						itemsRecord.get(ITEMS.MODEL_PRICE_GOLD),
						itemsRecord.get(ITEMS.MODEL_ICON),
						itemsRecord.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR) != null ? String.valueOf(getAvatarByIdString(itemsRecord.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR), AVATARS.HEADPOSTFIX)) : null
						));


			}
			return inventoryItemResults;

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static Object getAvatarByIdUint(String avatarId, TableField<AvatarsRecord, UInteger> col) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(avatarId)).fetchOne()).get(col);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}
	public static Object getAvatarByIdBoolean(String avatarId, TableField<AvatarsRecord, Boolean> col) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(avatarId)).fetchOne()).get(col);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static Object getAvatarByIdInt(String avatarId, TableField<AvatarsRecord, Integer> col) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(avatarId)).fetchOne()).get(col);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static Object getAvatarByIdLong(String avatarId, TableField<AvatarsRecord, Long> col) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(avatarId)).fetchOne()).get(col);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static Object getAvatarByIdDouble(String avatarId, TableField<AvatarsRecord, Double> col) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(avatarId)).fetchOne()).get(col);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static Object getAvatarByIdFloat(String avatarId, TableField<AvatarsRecord, Float> col) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(avatarId)).fetchOne()).get(col);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static Object getAvatarByIdString(String avatarId, TableField<AvatarsRecord, String> col) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(avatarId)).fetchOne()).get(col);

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}



	public static String generateRandomString(int length) {
		Random random = new Random();
		int leftLimit = 97; // letter 'a'
		int rightLimit = 122; // letter 'z'

		return random.ints(leftLimit, rightLimit + 1)
				.limit(length)
				.collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
				.toString();
	}

	public void updateXP(String avatarId, int xp, int type) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			// update xp by level type
			ctx.update(XP).set(XP.XP_, UInteger.valueOf(xp)).where(XP.AVATAR_ID.eq(avatarId).and(XP.XPLEVELTYPE.eq(UInteger.valueOf(type)))).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public UInteger getXPLevel(String avatarId, int type) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			// get xp by level type
			return Objects.requireNonNull(ctx.select(XP.LEVEL).from(XP).where(XP.AVATAR_ID.eq(avatarId).and(XP.XPLEVELTYPE.eq(UInteger.valueOf(type)))).fetchOne()).get(XP.LEVEL);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public ArrayList<ObjectMap<Object, Object>> setXP(String avatarId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ArrayList<ObjectMap<Object, Object>> xpLevels = new ArrayList<>();
			// update xp by level type
			ctx.select().from(XP).where(XP.AVATAR_ID.eq(avatarId)).forEach(
					record -> {
						int levelType = record.get(XP.XPLEVELTYPE).intValue();
						int level = record.get(XP.LEVEL).intValue();
						// for each xp level type (1-8) generate a map with the xp and level
						ObjectMap<Object, Object> xpLevel = new ObjectMap<>();
						xpLevel.put("xpleveltype", levelType);
						xpLevel.put("xp", record.get(XP.XP_));
						xpLevel.put("xpLevelTypeTitle", "test");
						xpLevel.put("xpLevelTypeColor", "test");
						xpLevel.put("level", level);
						xpLevel.put("cap", record.get(XP.CAP));
						xpLevel.put("updates", record.get(XP.UPDATES));
						xpLevels.add(xpLevel);
					}
			);
			return xpLevels;
			//

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public void updateXPLevel(String avatarId, int level, int type) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			// update level by level type
			ctx.update(XP).set(XP.LEVEL, UInteger.valueOf(level)).where(XP.AVATAR_ID.eq(avatarId).and(XP.XPLEVELTYPE.eq(UInteger.valueOf(type)))).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public void saveNPCAvatarDescription(Object avatarId, Object name, Object lastName, Object description) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.update(AI).set(AI.FIRSTNAME, name.toString()).set(AI.LASTNAME, lastName.toString()).set(AI.FULLNAME, name + lastName.toString()).set(AI.MOTTO, description.toString()).where(AI.AVATAR_ID.eq(avatarId.toString())).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public int getPrimaryXP(String avatarId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			// get xp by level type
			return Objects.requireNonNull(ctx.select(XP.XP_).from(XP).where(XP.AVATAR_ID.eq(avatarId).and(XP.XPLEVELTYPE.eq(UInteger.valueOf(8)))).fetchOne()).get(XP.XP_).intValue();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return 0;
	}

	public void updatePosition(String aid, String spaceId, Object values) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ObjectMap<String, Object> map = (ObjectMap<String, Object>) values;
			ctx.update(ONLINEUSERS).set(ONLINEUSERS.X, Double.parseDouble(String.valueOf(map.get("x")))).set(ONLINEUSERS.Y, Double.parseDouble(String.valueOf(map.get("y")))).set(ONLINEUSERS.Z, Double.parseDouble(String.valueOf(map.get("z")))).where(ONLINEUSERS.AVATAR_ID.eq(aid)).and(ONLINEUSERS.SPACE_ID.eq(ULong.valueOf(spaceId))).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public ObjectMap<String,Object> getPosition(String aid, String spaceId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			Record record = ctx.select().from(ONLINEUSERS).where(ONLINEUSERS.AVATAR_ID.eq(aid)).and(ONLINEUSERS.SPACE_ID.eq(ULong.valueOf(spaceId))).fetchOne();
			ObjectMap<String,Object> map = new ObjectMap<>();
			assert record != null;
			if (record.get(ONLINEUSERS.X).isNaN()) {
				return null;
			}
			map.put("x", record.get(ONLINEUSERS.X));
			map.put("y", record.get(ONLINEUSERS.Y));
			map.put("z", record.get(ONLINEUSERS.Z));
			return map;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public void clearPosition(String avatarId, String name) {
		try(Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			// allows null values
			ctx.update(ONLINEUSERS).setNull(ONLINEUSERS.X).setNull(ONLINEUSERS.Y).setNull(ONLINEUSERS.Z).where(ONLINEUSERS.AVATAR_ID.eq(avatarId)).and(ONLINEUSERS.SPACE_ID.eq(ULong.valueOf(name))).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

// OUTFITS
	/**
	 * Get the avatar's outfit
	 * @param aid avatar id
	 * @param uid user id
	 * @return outfit
	 */

	public ArrayList<Outfit> getOutfits(String aid, String uid) {
		ArrayList<Outfit> outfits = new ArrayList<>();
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);

			ctx.select().from(AVATAR_OUTFITS).where(AVATAR_OUTFITS.AVATAR_ID.eq((aid))).fetch().forEach(record -> {
				//convert localdatetime to date
				Date date = Date.from(record.get(AVATAR_OUTFITS.UPDATED_AT) != null ? record.get(AVATAR_OUTFITS.UPDATED_AT).atZone(ZoneId.systemDefault()).toInstant() : record.get(AVATAR_OUTFITS.CREATED_AT).atZone(ZoneId.systemDefault()).toInstant());
				outfits.add(new Outfit(record.get(AVATAR_OUTFITS.OUTFIT_ID), date, uid, record.get(AVATAR_OUTFITS.OUTFIT_CONFIG)));
			});
			return outfits;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public String addOutfit(String aid, String outfitConfig) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			String outfitId = generateRandomString(32);
			ctx.insertInto(AVATAR_OUTFITS, AVATAR_OUTFITS.OUTFIT_ID, AVATAR_OUTFITS.AVATAR_ID, AVATAR_OUTFITS.OUTFIT_CONFIG, AVATAR_OUTFITS.CREATED_AT).values(outfitId, aid, outfitConfig, new Timestamp(System.currentTimeMillis()).toLocalDateTime()).execute();
			return outfitId;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public void updateOutfit(String outfitID, String outfitConfig) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.update(AVATAR_OUTFITS).set(AVATAR_OUTFITS.OUTFIT_CONFIG, outfitConfig).set(AVATAR_OUTFITS.UPDATED_AT, new Timestamp(System.currentTimeMillis()).toLocalDateTime()).where(AVATAR_OUTFITS.OUTFIT_ID.eq(outfitID)).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public void deleteOutfit(String outfitID) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.deleteFrom(AVATAR_OUTFITS).where(AVATAR_OUTFITS.OUTFIT_ID.eq(outfitID)).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}

