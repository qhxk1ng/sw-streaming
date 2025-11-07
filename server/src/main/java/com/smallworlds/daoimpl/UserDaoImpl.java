package com.smallworlds.daoimpl;

import com.smallworlds.db.api.tables.records.UsersRecord;
import com.smallworlds.entities.User;
import com.smallworlds.util.ConnectionConfiguration;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.TableField;
import org.jooq.impl.DSL;
import org.jooq.types.UInteger;
import org.jooq.types.ULong;
import org.red5.io.utils.ObjectMap;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.scope.IScope;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

import static com.smallworlds.db.api.Tables.*;
import static com.smallworlds.util.ConnectionConfiguration.SERVERIP;
import static org.jooq.impl.SQLDataType.LOCALDATETIME;
import static org.jooq.impl.SQLDataType.TINYINT;

public class UserDaoImpl extends MultiThreadedApplicationAdapter {
    public static String getSessionId(String email, String pass) {
        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            //bcrypt pass and compare it to the one in the db
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            String hashed = ctx.select(USERS.PASSWORD)
                    .from(USERS)
                    .where(USERS.EMAIL.eq(email))
                    .fetchOne(USERS.PASSWORD);
            assert hashed != null;
            if (BCrypt.checkpw(pass, hashed)) {
//if the password is correct, get the user id
                UInteger uid = ctx.select(USERS.ID)
                        .from(USERS)
                        .where(USERS.EMAIL.eq(email))
                        .fetchOne(USERS.ID);
                //generate a session id
                return ctx.select(SESSIONS.SWSID)
                        .from(SESSIONS)
                        .where(SESSIONS.USER_ID.eq(uid))
                        .fetchOne(SESSIONS.SWSID);
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static User selectBySWSID(String session) {

//		createSharedObject(roomScope, "Avatars", false);
//		ISharedObject avatars = getSharedObject(roomScope, "Avatars");
//		avatars.acquire();

        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return ctx.select()
                    .from(USERS)
                    .join(SESSIONS)
                    .on(USERS.ID.eq(SESSIONS.USER_ID))
                    .where(SESSIONS.SWSID.eq(session))
                    .fetchOneInto(User.class);

        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        return null;


//        try {
//            connection = ConnectionConfiguration.getConnection();
//            preparedStatement = connection.prepareStatement("SELECT * FROM sessions WHERE SWSID = ?");
//            preparedStatement.setString(1, session);
//            resultSet = preparedStatement.executeQuery();
//
//            while (resultSet.next()) {
//                user.setId(resultSet.getInt("user_id"));
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            if (resultSet != null) {
//                try {
//                    resultSet.close();
//                } catch (SQLException e) {
//                    e.printStackTrace();
//                }
//            }
//            ItemsDaoImpl.close(connection, preparedStatement);
//        }
//
//        return user;
    }

    public User getSWSID(int uid) {
        User user = new User();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
//		createSharedObject(roomScope, "Avatars", false);
//		ISharedObject avatars = getSharedObject(roomScope, "Avatars");
//		avatars.acquire();
        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM sessions WHERE user_id = ?");
            preparedStatement.setInt(1, uid);
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                user.setSWSID(resultSet.getString("SWSID"));
                user.setExpires(resultSet.getTimestamp("expires_at"));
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

        return user;
    }

    public User getServerIP(IScope roomScope, int uid) {
        User user = new User();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
//		createSharedObject(roomScope, "Avatars", false);
//		ISharedObject avatars = getSharedObject(roomScope, "Avatars");
//		avatars.acquire();
        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM users WHERE id = ?");
            preparedStatement.setInt(1, uid);
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                user.setServerIP(resultSet.getString("serverIP"));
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

        return user;
    }

    public void updateOnlineStatus(IScope roomScope, String avatarId, boolean local) {

        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            if (ctx.fetchExists(ONLINEUSERS, ONLINEUSERS.AVATAR_ID.eq(avatarId))) {
                ctx.update(ONLINEUSERS)
                        .set(ONLINEUSERS.ONLINE, TINYINT.convert(1))
                        .set(ONLINEUSERS.LOCAL, TINYINT.convert(local))
                        .set(ONLINEUSERS.SPACE_ID, ULong.valueOf(roomScope.getName()))
                        .set(ONLINEUSERS.UPDATED_AT, LOCALDATETIME.convert(new Timestamp(System.currentTimeMillis())))
                        .where(ONLINEUSERS.AVATAR_ID.eq(avatarId))
                        .execute();
            } else {
                ctx.insertInto(ONLINEUSERS, ONLINEUSERS.SPACE_ID, ONLINEUSERS.AVATAR_ID, ONLINEUSERS.ONLINE, ONLINEUSERS.CREATED_AT)
                        .values(ULong.valueOf(roomScope.getName()), avatarId, TINYINT.convert(1), LOCALDATETIME.convert(new Timestamp(System.currentTimeMillis())))
                        .execute();
            }
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
    }

    public void deleteOnlineStatus(IScope roomScope, String avatarId) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            if (ctx.fetchExists(ONLINEUSERS, ONLINEUSERS.AVATAR_ID.eq(avatarId))) {
                ctx.update(ONLINEUSERS)
                        .set(ONLINEUSERS.ONLINE, TINYINT.convert(0))
                        .set(ONLINEUSERS.UPDATED_AT, LOCALDATETIME.convert(new Timestamp(System.currentTimeMillis())))
                        .where(ONLINEUSERS.AVATAR_ID.eq(avatarId))
                        .execute();
            }
        }
            catch(SQLException e)
            {
                e.printStackTrace();
            }

    }

    public User login(Object email, String password, Object tfa) {
        User user = new User();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        var hash = "";

        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM users WHERE email = ?");
            preparedStatement.setObject(1, email, Types.VARCHAR);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                // check password
                hash = resultSet.getString("password");
                if (BCrypt.checkpw(password, hash)) {
                    user.setId(resultSet.getInt("id"));
                    user.setEmail(resultSet.getString("email"));
                    user.setPrimaryGroupId(resultSet.getInt("primaryGroupId"));
                    user.setFirstName(resultSet.getString("firstName"));
                    user.setLastName(resultSet.getString("lastName"));
                } else
                    user.setEmail(resultSet.getString("email"));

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
        return user;
    }

    public ObjectMap<Object, Object> getPermissions(int primaryGroupId) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ObjectMap<Object, Object> permission = new ObjectMap<>();

        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT permissionId FROM user_groups WHERE id = ?");
            preparedStatement.setInt(1, primaryGroupId);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String[] permissions = resultSet.getNString("permissionId").split(", ");
                for (String s : permissions) {
                    permission.put(s, true);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ItemsDaoImpl.close(connection, preparedStatement);
        }
        return permission;
    }

    public void updateUserTokens(int uid, BigDecimal i) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(USERS).set(USERS.TOKENBALANCE, USERS.TOKENBALANCE.subtract(i)).where(USERS.ID.eq(UInteger.valueOf(uid))).execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void updateUserGold(int uid, BigDecimal i)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(USERS).set(USERS.GOLDBALANCE, USERS.GOLDBALANCE.subtract(i)).where(USERS.ID.eq(UInteger.valueOf(uid))).execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void addUserGold(int uid, BigDecimal i)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(USERS).set(USERS.GOLDBALANCE, USERS.GOLDBALANCE.add(i)).where(USERS.ID.eq(UInteger.valueOf(uid))).execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void addUserTokens(int uid, BigDecimal i) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(USERS).set(USERS.TOKENBALANCE, USERS.TOKENBALANCE.add(i)).where(USERS.ID.eq(UInteger.valueOf(uid))).execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateUserCP(int uid, BigDecimal i)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(USERS).set(USERS.CITIZENPOINTS, USERS.CITIZENPOINTS.add(i)).where(USERS.ID.eq(UInteger.valueOf(uid))).execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateUserCLevel(int id, BigDecimal bigDecimal) {
        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(USERS).set(USERS.CITIZENLEVEL, USERS.CITIZENLEVEL.add(bigDecimal)).where(USERS.ID.eq(UInteger.valueOf(id))).execute();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public void clearOnlineUsers() {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.select().from(USERS).where(USERS.SERVERIP.eq(SERVERIP)).fetch().forEach(user ->
            {
                try {
                    ctx.deleteFrom(ONLINEUSERS).where(ONLINEUSERS.AVATAR_ID.eq(String.valueOf(user.get(USERS.ID)))).execute();
                } catch (Exception e) {
                    e.printStackTrace();
                }

            });
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getChoosenAvatar(int userId) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return ctx.select(USERS.DEFAULTAVATAR).from(USERS).where(USERS.ID.eq(UInteger.valueOf(userId))).fetchOne().get(USERS.DEFAULTAVATAR);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static Object getUserByIdInt(UInteger avatarId, TableField<UsersRecord, Integer> col)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return Objects.requireNonNull(ctx.select().from(USERS).where(USERS.ID.eq(avatarId)).fetchOne()).get(col);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Object getUserByIdLong(UInteger avatarId, TableField<UsersRecord, Long> col)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return Objects.requireNonNull(ctx.select().from(USERS).where(USERS.ID.eq(avatarId)).fetchOne()).get(col);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Object getUserByIdString(UInteger avatarId, TableField<UsersRecord, String> col)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return Objects.requireNonNull(ctx.select().from(USERS).where(USERS.ID.eq(avatarId)).fetchOne()).get(col);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Object getUserByIdBigDecimal(UInteger avatarId, TableField<UsersRecord, BigDecimal> col)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return Objects.requireNonNull(ctx.select().from(USERS).where(USERS.ID.eq(avatarId)).fetchOne()).get(col);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Object getUserByIdBoolean(UInteger avatarId, TableField<UsersRecord, Boolean> col)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return Objects.requireNonNull(ctx.select().from(USERS).where(USERS.ID.eq(avatarId)).fetchOne()).get(col);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Object getUserByIdLocalDateTime(UInteger avatarId, TableField<UsersRecord, LocalDateTime> col)
    {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return Objects.requireNonNull(ctx.select().from(USERS).where(USERS.ID.eq(avatarId)).fetchOne()).get(col);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static ArrayList<Map<String,Object>> getActionBarItems(UInteger uId)
    {
        try (Connection connection = ConnectionConfiguration.getConnection())
        {
            //foreach (actionbar::where('actionbaritem_user_id', functions::getUser('id'))->get() as $item)
            //        {
            //            $arr[] = $item->toArray();
            //        }
            //        return $arr;
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ArrayList<Map<String, Object>> arr = new ArrayList<>();
            ctx.select().from(ACTIONBAR).where(ACTIONBAR.ACTIONBARITEM_USER_ID.eq(uId)).fetch().forEach(actionbarRecord -> arr.add(actionbarRecord.intoMap()));
            //remove created_at and updated_at from the map (Laravel cleanup!)
            for (Map<String, Object> map : arr)
            {
                map.remove("created_at");
                map.remove("updated_at");
            }
            return arr;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return null;
    }



}
