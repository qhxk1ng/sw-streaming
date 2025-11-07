package com.smallworlds.daoimpl;

import com.smallworlds.dao.SpaceDao;
import com.smallworlds.entities.Spaces;
import com.smallworlds.entities.avatar.Avatars;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.util.ConnectionConfiguration;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.types.UInteger;
import org.jooq.types.ULong;
import org.red5.io.utils.ObjectMap;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.so.ISharedObject;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.smallworlds.daoimpl.CatalogDaoImpl.resp;
import static com.smallworlds.db.api.Tables.*;
import static com.smallworlds.permissions.UserPermissions.SPACE_ADMIN;
import static com.smallworlds.service.errors.ErrorCodes.DO_NOT_HAVE_PERMISSION;
import static com.smallworlds.service.errors.ErrorCodes.INTERNAL_ERROR;

public class SpacesDaoImpl extends MultiThreadedApplicationAdapter implements SpaceDao {

	public static void temporaryBanAvatar(int spaceId, String avatar_id) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext create = DSL.using(connection, SQLDialect.MARIADB);
			create.insertInto(SPACE_BANS)
					.set(SPACE_BANS.SPACE_ID, ULong.valueOf(spaceId))
					.set(SPACE_BANS.AVATAR_ID, avatar_id)
					.set(SPACE_BANS.EXPIRES, LocalDateTime.now().plusMinutes(5))
					.set(SPACE_BANS.CREATED_AT, LocalDateTime.now())
					.set(SPACE_BANS.UPDATED_AT, LocalDateTime.now())
					.execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}


	public static Spaces selectById(int id) {
		Spaces space = new Spaces();
		try(Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.select().from(AVATAR_SPACES, SPACE_MODELS).where(AVATAR_SPACES.ID.eq(ULong.valueOf(id))).and(AVATAR_SPACES.MODELID.eq(SPACE_MODELS.MODEL_ID)).fetch();
			space = ctx.select().from(AVATAR_SPACES, SPACE_MODELS).where(AVATAR_SPACES.ID.eq(ULong.valueOf(id))).and(AVATAR_SPACES.MODELID.eq(SPACE_MODELS.MODEL_ID)).fetchOneInto(Spaces.class);
			return space;
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return space;
	}
	public static Spaces selectByAlias(String name) {
		Spaces space = new Spaces();
		try(Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
//			ctx.select().from(AVATAR_SPACES, SPACE_MODELS).where(AVATAR_SPACES.ALIAS.eq(name)).and(AVATAR_SPACES.MODELID.eq(SPACE_MODELS.MODEL_ID)).fetch();
			space = ctx.select().from(AVATAR_SPACES, SPACE_MODELS).where(AVATAR_SPACES.ALIAS.like(name)).and(AVATAR_SPACES.MODELID.eq(SPACE_MODELS.MODEL_ID)).fetchOneInto(Spaces.class);
			return space;
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return space;
	}

	public static Spaces selectByAvatarName(String avatarName) {
		Spaces space = new Spaces();
		Avatars avatar = new Avatars();
		try(Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			Number homespaceID = Objects.requireNonNull(ctx.select(AVATARS.HOMESPACEID).from(AVATARS).where(AVATARS.FULLNAME.like('%' + avatarName + '%')).stream().findFirst().orElse(null)).get(AVATARS.HOMESPACEID);

//			avatar = ctx.select().from(AVATARS).where(AVATARS.FULLNAME.like('%' + avatarName +'%')).fetchOneInto(Avatars.class);
//			assert avatar != null;
			if (homespaceID == null)
			{

				String number = avatarName.replaceAll("[^0-9]", "");
				String fullName = avatarName.replace(number, "");
				Number nameInstance = ctx.select(AVATARS.NAMEINSTANCE).from(AVATARS).where(AVATARS.FULLNAME.like(fullName)).fetchOneInto(Number.class);
				assert nameInstance != null;
				space = ctx.select().from(AVATAR_SPACES, SPACE_MODELS).where(AVATAR_SPACES.ID.eq(ULong.valueOf(nameInstance.intValue()))).and(SPACE_MODELS.MODEL_ID.eq(AVATAR_SPACES.MODELID)).fetchOneInto(Spaces.class);
				return space;

//				avatar = ctx.select().from(AVATARS.where(AVATARS.FULLNAME.like(fullName))).where(AVATARS.NAMEINSTANCE.eq(Integer.valueOf(number))).fetchOneInto(Avatars.class);

			}
			assert avatar != null;
			space = ctx.select().from(AVATAR_SPACES, SPACE_MODELS).where(AVATAR_SPACES.ID.eq(ULong.valueOf(Long.parseLong(homespaceID.toString())))).and(AVATAR_SPACES.MODELID.eq(SPACE_MODELS.MODEL_ID)).fetchOneInto(Spaces.class);
			return space;
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return space;
	}

	public static void addFav(String aid, ULong spaceId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext create = DSL.using(connection, SQLDialect.MARIADB);
			create.insertInto(SPACE_FAVORITES)
					.set(SPACE_FAVORITES.AVATAR_ID, aid)
					.set(SPACE_FAVORITES.SPACE_ID, spaceId)
					.set(SPACE_FAVORITES.CREATED_AT, LocalDateTime.now())
					.set(SPACE_FAVORITES.UPDATED_AT, LocalDateTime.now())
					.execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static void removeFav(String aid, ULong spaceId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext create = DSL.using(connection, SQLDialect.MARIADB);
			create.delete(SPACE_FAVORITES)
					.where(SPACE_FAVORITES.AVATAR_ID.eq(aid))
					.and(SPACE_FAVORITES.SPACE_ID.eq(spaceId))
					.execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static Object saveSpaceSnapshot(int uid, int spaceId, String source, String thumb) {
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
			ObjectMap<String, Boolean> permissions = avatarsDao.getUserPermissions(uid);
			boolean isSpaceAdmin = false;
			for (Map.Entry<String, Boolean> entry : permissions.entrySet()) {
				if (entry.getKey().contains(SPACE_ADMIN))
				{
					isSpaceAdmin = true;
					break;
				}
			}
			if (ctx.fetchExists(ctx.select().from(AVATAR_SPACES).where(AVATAR_SPACES.USER_ID.eq(UInteger.valueOf(uid)).and(AVATAR_SPACES.ID.eq(ULong.valueOf(spaceId))))) || isSpaceAdmin )
			{
				if (isSpaceAdmin)
					ctx.update(AVATAR_SPACES).set(AVATAR_SPACES.SPACESNAPSHOTSOURCE, source).set(AVATAR_SPACES.SPACETHUMBNAILSOURCE, thumb).set(AVATAR_SPACES.UPDATED_AT, LocalDateTime.now()).where(AVATAR_SPACES.ID.eq(ULong.valueOf(spaceId))).execute();
				else
					ctx.update(AVATAR_SPACES).set(AVATAR_SPACES.SPACESNAPSHOTSOURCE, source).set(AVATAR_SPACES.SPACETHUMBNAILSOURCE, thumb).set(AVATAR_SPACES.UPDATED_AT, LocalDateTime.now()).where(AVATAR_SPACES.USER_ID.eq(UInteger.valueOf(uid))).and(AVATAR_SPACES.ID.eq(ULong.valueOf(spaceId))).execute();
				return new ServiceResult();
			}
			else
				return new ServiceResult(false, DO_NOT_HAVE_PERMISSION);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return new ServiceResult(false, INTERNAL_ERROR);
	}

	public static boolean isOwner(String aid, ULong uLong) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.fetchExists(ctx.select().from(AVATAR_SPACES).where(AVATAR_SPACES.USER_ID.eq(UInteger.valueOf(Integer.parseInt(aid))).and(AVATAR_SPACES.ID.eq(uLong))));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	@Override
	public Spaces selectModelById(int id) {
		Spaces model = new Spaces();
		Connection connection = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;

		try {
			connection = ConnectionConfiguration.getConnection();
			preparedStatement = connection.prepareStatement("SELECT * FROM space_models WHERE model_id = ?");
			preparedStatement.setInt(1, id);
			resultSet = preparedStatement.executeQuery();

			while (resultSet.next())
			{
				model.setModel_source(resultSet.getString("model_source"));
			}
//			log.info("Space Id & Name",spaceSelect.getId()+", "+spaceSelect.getName() );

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

		return model;
	}

	public void updateWindowWidget(Object id,Object windowWidgetConfig) {
//		UPDATE avatar_spaces SET avatar_spaces.window_widget_config=@data WHERE avatar_spaces.id=
		Connection connection = null;
		PreparedStatement preparedStatement = null;
//		Object id = Red5.getConnectionLocal().getScope().getName();
//		ISharedObject so = getSharedObject(Red5.getConnectionLocal().getScope(), "Space."+id+".WindowWidgetConfig");
////		ISharedObject space = getSharedObject(roomScope, "Space" );
//		if (!so.isAcquired())
//			so.acquire();

		try {

			connection = ConnectionConfiguration.getConnection();
			preparedStatement = connection.prepareStatement("UPDATE avatar_spaces SET avatar_spaces.windowWidgetConfig= ? WHERE avatar_spaces.id= ?");
			preparedStatement.setObject(1, windowWidgetConfig, Types.VARCHAR);
			preparedStatement.setObject(2, id, Types.BIGINT);
			preparedStatement.executeUpdate();
		}
		catch (Exception e) {
			e.printStackTrace();

		}
		finally {
			ItemsDaoImpl.close(connection, preparedStatement);
		}
	}

    public void updateSpace(int uid, String sessionId, IScope roomScope, Object id, Object name, Object description, Object access, Object config, Object showInPlacesPanel, Object joinChannel, Object instanceable, Object maxVisitors, Object spaceGroupId)
	{
		Connection connection = null;
		PreparedStatement preparedStatement = null;
		ISharedObject space = getSharedObject(roomScope, "Space" );
		try
		{
			connection = ConnectionConfiguration.getConnection();
			preparedStatement = connection.prepareStatement("UPDATE avatar_spaces, sessions SET  avatar_spaces.name = ?, avatar_spaces.desc =?, avatar_spaces.config = ?, avatar_spaces.accessControl = ?, avatar_spaces.showInPlacePanel = ?, avatar_spaces.instanceable = ?, avatar_spaces.maxVisitors = ? WHERE avatar_spaces.id = ? AND sessions.user_id = ? AND sessions.SWSID = ?");
			preparedStatement.setObject(1, name, Types.VARCHAR);
			preparedStatement.setObject(2, description, Types.VARCHAR);
			preparedStatement.setObject(3, config, Types.NVARCHAR);
			preparedStatement.setObject(4, access, Types.VARCHAR);
			preparedStatement.setObject(5, showInPlacesPanel, Types.BOOLEAN);
			preparedStatement.setObject(6, instanceable, Types.BOOLEAN);
			preparedStatement.setObject(7, maxVisitors, Types.DOUBLE);
			preparedStatement.setObject(8, id, Types.BIGINT);
			preparedStatement.setObject(9, uid, Types.INTEGER);
			preparedStatement.setObject(10, sessionId, Types.VARCHAR);

			preparedStatement.executeUpdate();
			if(!space.isAcquired())
				space.acquire();
			space.beginUpdate();
			space.setAttribute("name", name);
			space.setAttribute("details", description);
			space.setAttribute("config", config);
			space.setAttribute("access", access);
			space.setAttribute("showInPlacesPanel", showInPlacesPanel);
			space.setAttribute("instanceable", instanceable);
			space.setAttribute("maxVisitors", maxVisitors);
			space.endUpdate();
//			space.setDirty("");
//			space.notifyAll();
			space.sendMessage("refreshRole", List.of(new Object[]{}));
			space.setDirty("refreshRole");

		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			ItemsDaoImpl.close(connection, preparedStatement);
		}
    }

    public void updateSpacePassword(int userId, String sessionId, IScope roomScope, Object spaceId, Object password)
	{
		Connection connection = null;
		PreparedStatement preparedStatement = null;
//		ISharedObject space = getSharedObject(roomScope, "Space" );
		try
		{
			connection = ConnectionConfiguration.getConnection();
			preparedStatement = connection.prepareStatement("UPDATE avatar_spaces, sessions SET avatar_spaces.password = ? WHERE avatar_spaces.id = ? AND sessions.user_id = ? AND sessions.SWSID = ?");
			preparedStatement.setObject(1, password, Types.VARCHAR);
			preparedStatement.setObject(2, spaceId, Types.BIGINT);
			preparedStatement.setObject(3, userId, Types.INTEGER);
			preparedStatement.setObject(4, sessionId, Types.VARCHAR);
			preparedStatement.executeUpdate();
//			if(!space.isAcquired())
//				space.acquire();
//			space.beginUpdate();
//			space.setAttribute("password", password);
//			space.endUpdate();
//			space.setDirty("");
//			space.notifyAll();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			ItemsDaoImpl.close(connection, preparedStatement);
		}
	}

	public static boolean isMember(String avatarId, int spaceId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.fetchExists(ctx.select().from(SPACE_MEMBERS).where(SPACE_MEMBERS.AVATAR_ID.eq(avatarId).and(SPACE_MEMBERS.SPACE_ID.eq(ULong.valueOf(spaceId))).and(SPACE_MEMBERS.SPACEROLE_ID.eq(ULong.valueOf(3)))));
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
		return false;
	}
	public static boolean isContributor(String avatarId, int spaceId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.fetchExists(ctx.select().from(SPACE_MEMBERS).where(SPACE_MEMBERS.AVATAR_ID.eq(avatarId).and(SPACE_MEMBERS.SPACE_ID.eq(ULong.valueOf(spaceId))).and(SPACE_MEMBERS.SPACEROLE_ID.eq(ULong.valueOf(2)))));
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
		return false;
	}
	public static boolean isOfficer(String avatarId, int spaceId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.fetchExists(ctx.select().from(SPACE_MEMBERS).where(SPACE_MEMBERS.AVATAR_ID.eq(avatarId).and(SPACE_MEMBERS.SPACE_ID.eq(ULong.valueOf(spaceId))).and(SPACE_MEMBERS.SPACEROLE_ID.eq(ULong.valueOf(1)))));
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
		return false;
	}

	public void addMember(IScope roomScope, String avatarId, int spaceId, int roleId)
	{
		ISharedObject avatars = getSharedObject(roomScope, "Avatars" );
		ISharedObject avi = getSharedObject(roomScope, "Avatar." + avatarId);
		ISharedObject space = getSharedObject(roomScope, "Space");
//		space.setAttribute("roleChange", true);
//		space.setDirty("roleChange");

//			avatar.setAttribute("roleEdit", false); //
//			avatar.setAttribute("roleDesc", "Guest");
//			avatar.setAttribute("roleOfficer", false);
//			avatar.setAttribute("roleAccess", false);

		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			if (ctx.fetchExists(ctx.select().from(SPACE_MEMBERS).where(SPACE_MEMBERS.AVATAR_ID.eq(avatarId).and(SPACE_MEMBERS.SPACE_ID.eq(ULong.valueOf(spaceId))))))
			{
				ctx.update(SPACE_MEMBERS).set(SPACE_MEMBERS.SPACEROLE_ID, ULong.valueOf(roleId)).set(SPACE_MEMBERS.UPDATED_AT, LocalDateTime.now()).where(SPACE_MEMBERS.AVATAR_ID.eq(avatarId).and(SPACE_MEMBERS.SPACE_ID.eq(ULong.valueOf(spaceId)))).execute();
			}
			else
			{
				ctx.insertInto(SPACE_MEMBERS)
						.set(SPACE_MEMBERS.AVATAR_ID, avatarId)
						.set(SPACE_MEMBERS.SPACE_ID, ULong.valueOf( spaceId))
						.set(SPACE_MEMBERS.SPACEROLE_ID, ULong.valueOf(roleId))
						.set(SPACE_MEMBERS.CREATED_AT, LocalDateTime.now())
						.set(SPACE_MEMBERS.UPDATED_AT, LocalDateTime.now())
						.execute();
			}
			if (avi != null) {
				avatars.acquire();
				avi.acquire();
				avatars.setDirty(avatarId);
				space.sendMessage("refreshRole", List.of(new Object[]{}));
				space.setDirty("refreshRole");
				switch (roleId) {
					case 1 -> {
						//Officer
						avi.beginUpdate();
						avi.setAttribute("roleEdit", true);
						avi.setAttribute("roleDesc", "Officer");
						avi.setAttribute("roleOfficer", true);
						avi.setAttribute("roleAccess", true);
						avi.endUpdate();
					}
					case 2 -> {
						avi.beginUpdate();
						avi.setAttribute("roleEdit", true);
						avi.setAttribute("roleDesc", "Contributor");
						avi.setAttribute("roleOfficer", false);
						avi.setAttribute("roleAccess", true);
						avi.endUpdate();
					}
					case 3 -> {
						avi.beginUpdate();
						avi.setAttribute("roleEdit", false);
						avi.setAttribute("roleDesc", "Member");
						avi.setAttribute("roleOfficer", false);
						avi.setAttribute("roleAccess", true);
						avi.endUpdate();
					}
				}
				avatars.release();
				avi.release();
			}

		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public void removeMember(IScope roomScope, String avatarId, int spaceId)
	{
		ISharedObject avatars = getSharedObject(roomScope, "Avatars" );
		ISharedObject avi = getSharedObject(roomScope, "Avatar." + avatarId);
		ISharedObject space = getSharedObject(roomScope, "Space");
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.delete(SPACE_MEMBERS).where(SPACE_MEMBERS.AVATAR_ID.eq(avatarId).and(SPACE_MEMBERS.SPACE_ID.eq(ULong.valueOf(spaceId)))).execute();
			if (avi != null)
			{
				avi.beginUpdate();
				avi.setAttribute("roleEdit", false);
				avi.setAttribute("roleDesc", "Guest");
				avi.setAttribute("roleOfficer", false);
				avi.setAttribute("roleAccess", true);
				avi.endUpdate();
				avatars.setDirty(avatarId);
				space.sendMessage("refreshRole", List.of(new Object[]{}));
				space.setDirty("refreshRole");
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
		}


	}

	public static String getSpaceBanReason(int spaceId, String avatarId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.select(SPACE_BANS.REASON).from(SPACE_BANS).where(SPACE_BANS.SPACE_ID.eq(ULong.valueOf(spaceId)).and(SPACE_BANS.AVATAR_ID.eq(avatarId))).fetchOne(SPACE_BANS.REASON);
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public boolean isBanned(String avatarId, int spaceId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.fetchExists(ctx.select().from(SPACE_BANS).where(SPACE_BANS.AVATAR_ID.eq(avatarId).and(SPACE_BANS.SPACE_ID.eq(ULong.valueOf(spaceId)))));
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
	public boolean hasExpires(String avatarId, int spaceId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.fetchExists(ctx.select().from(SPACE_BANS).where(SPACE_BANS.AVATAR_ID.eq(avatarId).and(SPACE_BANS.SPACE_ID.eq(ULong.valueOf(spaceId))).and(SPACE_BANS.EXPIRES.isNotNull())));
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
	public LocalDateTime getBanTime(String avatarId, int spaceId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.select(SPACE_BANS.EXPIRES).from(SPACE_BANS).where(SPACE_BANS.AVATAR_ID.eq(avatarId).and(SPACE_BANS.SPACE_ID.eq(ULong.valueOf(spaceId)))).fetchOne(SPACE_BANS.EXPIRES);
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public void removeTempBan(String avatarId, int spaceId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.delete(SPACE_BANS).where(SPACE_BANS.AVATAR_ID.eq(avatarId).and(SPACE_BANS.SPACE_ID.eq(ULong.valueOf(spaceId)))).execute();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static boolean isFav(String aid, ULong spaceId)
	{
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			return ctx.fetchExists(ctx.select().from(SPACE_FAVORITES).where(SPACE_FAVORITES.AVATAR_ID.eq(aid).and(SPACE_FAVORITES.SPACE_ID.eq(spaceId))));
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public static ArrayList<Object> getFavs(String aid)
	{
		ArrayList<Object> favs = new ArrayList<>();
		try (Connection connection = ConnectionConfiguration.getConnection())
		{
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ObjectMap<Object, Object> favMap = new ObjectMap<>();
		    ctx.select().from(SPACE_FAVORITES).where(SPACE_FAVORITES.AVATAR_ID.eq(aid)).stream().map(record ->
					{
						favMap.put("spaceId", record.get(SPACE_FAVORITES.SPACE_ID));
						return favMap;
		    }).forEach(_ -> resp(aid, favs, ctx, favMap));
			return favs;

		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return new ArrayList<>();
	}
	public static ArrayList<Object> getMySpaces(UInteger uid, String aid) {
		ArrayList<Object> spaces = new ArrayList<>();
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ObjectMap<Object, Object> spaceMap = new ObjectMap<>();
			ctx.select().from(AVATAR_SPACES).where(AVATAR_SPACES.USER_ID.eq(uid)).and(AVATAR_SPACES.ACTIVE.eq(Byte.valueOf("1"))).stream().map(record -> {
				spaceMap.put("spaceId", record.get(AVATAR_SPACES.ID));
				return spaceMap;
			}).forEach(record -> resp(aid, spaces, ctx, spaceMap));
			return spaces;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return new ArrayList<>();

	}

	public static void makeHomeSpace(String aid, Integer spaceId) {
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ctx.update(AVATARS).set(AVATARS.HOMESPACEID, spaceId).where(AVATARS.AVATAR_ID.eq(aid)).execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static ArrayList<Object> getForSaleSpaces(String aid) {
		ArrayList<Object> spaces = new ArrayList<>();
		try (Connection connection = ConnectionConfiguration.getConnection()) {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ObjectMap<Object, Object> spaceMap = new ObjectMap<>();
			ctx.select().from(AVATAR_SPACES).where(AVATAR_SPACES.FORSALE.eq("Y")).and(AVATAR_SPACES.USER_ID.eq(UInteger.valueOf(65))).stream().map(record -> {
				spaceMap.put("spaceId", record.get(AVATAR_SPACES.ID));
				return spaceMap;
			}).forEach(_ -> resp(aid, spaces, ctx, spaceMap));
			return spaces;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return new ArrayList<>();
	}

		public static ArrayList<Object> searchSpaces(String search) {
		ArrayList<Object> spaces = new ArrayList<>();
		try (Connection connection = ConnectionConfiguration.getConnection())  {
			DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
			ObjectMap<Object, Object> spaceMap = new ObjectMap<>();
			ctx.select().from(AVATAR_SPACES).where(AVATAR_SPACES.NAME.like("%"+search+"%")).stream().map(
					record -> {
						spaceMap.put("spaceId", record.get(AVATAR_SPACES.ID));
						return spaceMap;
					}).forEach(_ -> resp(null, spaces, ctx, spaceMap));
			return spaces;
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		return new ArrayList<>();
	}
}
