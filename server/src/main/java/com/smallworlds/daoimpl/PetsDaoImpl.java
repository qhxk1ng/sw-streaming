package com.smallworlds.daoimpl;

import com.smallworlds.db.api.Tables;
import com.smallworlds.entities.avatar.Pet;
import com.smallworlds.util.CompressionUtil;
import com.smallworlds.util.ConnectionConfiguration;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.types.UInteger;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.so.ISharedObject;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import static com.smallworlds.db.api.tables.AvatarPets.AVATAR_PETS;

public class PetsDaoImpl extends MultiThreadedApplicationAdapter
{
    public Pet getPet(String id)
    {
        Pet pet = new Pet();
        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            if (ctx.select().from(AVATAR_PETS).where(AVATAR_PETS.STRINGID.eq(id)).fetch().isEmpty())
            {
                ctx.select().from(Tables.AI).where(Tables.AI.AVATAR_ID.eq(id)).fetch().forEach(result ->
                {
                    pet.setAvatar_id(String.valueOf(result.get(Tables.AI.AVATAR_ID)));
                    pet.setConfig(String.valueOf(result.get(Tables.AI.CONFIGSTRING)));
                    pet.setPetOwner(String.valueOf(result.get(Tables.AI.OWNERID)));
                    pet.setSnapshotPostfix(String.valueOf(result.get(Tables.AI.SNAPSHOTPOSTFIX)));
                    pet.setHeadPostfix(String.valueOf(result.get(Tables.AI.HEADPOSTFIX)));
                    pet.setFirstName(String.valueOf(result.get(Tables.AI.FIRSTNAME)));
                    pet.setBio(String.valueOf(result.get(Tables.AI.MOTTO)));
                    pet.setPetAction(String.valueOf(result.get(Tables.AI.MEMORYSTRING)));
                });
            } else {
                ctx.select().from(Tables.AVATAR_PETS).where(Tables.AVATAR_PETS.STRINGID.eq(id)).fetch().forEach(result ->
                {
                    pet.setAvatar_id(String.valueOf(result.get(Tables.AVATAR_PETS.STRINGID)));
                    pet.setConfig(String.valueOf(result.get(Tables.AVATAR_PETS.CONFIGSTRING)));
                    pet.setPetOwner(String.valueOf(result.get(Tables.AVATAR_PETS.OWNERID)));
                    pet.setSnapshotPostfix(String.valueOf(result.get(Tables.AVATAR_PETS.SNAPSHOTPOSTFIX)));
                    pet.setHeadPostfix(String.valueOf(result.get(Tables.AVATAR_PETS.HEADPOSTFIX)));
                    pet.setFirstName(String.valueOf(result.get(Tables.AVATAR_PETS.NAME)));
                    pet.setBio(String.valueOf(result.get(Tables.AVATAR_PETS.MOTTO)));
                    pet.setPetAction(String.valueOf(result.get(Tables.AVATAR_PETS.MEMORYSTRING)));
                });
            }
        }
        catch(SQLException e) {
            e.printStackTrace();
        }
        return pet;
    }

    public void setSharedPet(IScope roomScope, String pid, int uid, String aid)
    {
        // uid is the user id not yet implemented
        Pet pet = getPet(pid);
        createSharedObject(roomScope, "Avatar."+ pid, false);
        ISharedObject avatar = getSharedObject(roomScope, "Avatar."+ pid);
        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            Record result = ctx.select().from(Tables.AVATARS, Tables.USERS, Tables.XP, Tables.AVATAR_PETS).where(Tables.AVATARS.AVATAR_ID.eq(aid).and(Tables.USERS.ID.eq(UInteger.valueOf(uid))).and(Tables.XP.AVATAR_ID.eq(Tables.AVATARS.AVATAR_ID)).and(Tables.AVATAR_PETS.OWNERID.eq(Tables.AVATARS.AVATAR_ID))).fetch().get(0);
                avatar.acquire();
                avatar.beginUpdate();
                avatar.setAttribute("cid", "ai.pet.PetAvatar");
                avatar.setAttribute("uid", pet.getAvatar_id());
                AvadroidDaoImpl.shared_aiAttr(pet, avatar);
                avatar.setAttribute("lastName", "");
                avatar.setAttribute("nameInstance", "");
                avatar.setAttribute("bio", pet.getBio()); //NO LONGER USED IN NEWER VERSIONS
                avatar.setAttribute("gold", result.getValue(Tables.USERS.GOLDBALANCE));
                avatar.setAttribute("config", result.getValue(AVATAR_PETS.CONFIGSTRING));
                avatar.setAttribute("animationState", null);
                avatar.setAttribute("speedScale", 2);
                avatar.setAttribute("bounds", "NaN,NaN,NaN,NaN,NaN,NaN");
                avatar.setAttribute("speechBubble", 0);
                avatar.setAttribute("alertFilter", 1);
                avatar.setAttribute("widget", "");
                avatar.setAttribute("animation", null);
                avatar.setAttribute("item", "");
                avatar.setAttribute("widgetIcon", "");
                avatar.setAttribute("dirtySnapshot", false);
                avatar.setAttribute("dnd", false);
                avatar.setAttribute("afk", false);
                String config = CompressionUtil.uncompress(result.getValue(AVATAR_PETS.CONFIGSTRING));
                if (config.contains("pets/designs/cat_design.xml")) {
                    avatar.setAttribute("model", "pets/body/base/cat/cat.xml");
                } else if (config.contains("pets/designs/dog_design.xml")) {
                    avatar.setAttribute("model", "pets/body/base/dog/dog.xml");
                }
                avatar.setAttribute("blocking", true);
                avatar.setAttribute("gridActive", true);
                avatar.setAttribute("petOwner", pet.getPetOwner());
                avatar.setAttribute("petAction", pet.getPetAction());
                avatar.endUpdate();
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isMyPet(String id, Object petId)
    {
        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return !ctx.select().from(Tables.AVATAR_PETS).where(Tables.AVATAR_PETS.STRINGID.eq(String.valueOf(petId))).and(Tables.AVATAR_PETS.OWNERID.eq(id)).fetch().isEmpty();
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isPet(Object avatarId)
    {
        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return !ctx.select().from(Tables.AVATAR_PETS).where(Tables.AVATAR_PETS.STRINGID.eq(String.valueOf(avatarId))).fetch().isEmpty();
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
        return false;
    }

    public void savePetDescription(Object avatarId, Object name, Object description)
    {

        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(Tables.AVATAR_PETS).set(Tables.AVATAR_PETS.MOTTO, String.valueOf(description)).where(Tables.AVATAR_PETS.STRINGID.eq(String.valueOf(avatarId))).execute();
            ctx.update(Tables.AVATAR_PETS).set(Tables.AVATAR_PETS.NAME, String.valueOf(name)).where(Tables.AVATAR_PETS.STRINGID.eq(String.valueOf(avatarId))).execute();
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
    }
}
