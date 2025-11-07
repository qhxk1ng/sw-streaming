package com.smallworlds.daoimpl;

import com.smallworlds.entities.Spaces;
import com.smallworlds.entities.avatar.Ai;
import com.smallworlds.entities.avatar.Avatars;
import com.smallworlds.entities.avatar.Pet;
import com.smallworlds.util.CompressionUtil;
import com.smallworlds.util.ConnectionConfiguration;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.red5.io.utils.ObjectMap;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.so.ISharedObject;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;

import static com.smallworlds.db.api.Tables.AVATARS;
import static com.smallworlds.db.api.Tables.AVATAR_ITEMS;
import static com.smallworlds.db.api.tables.Ai.AI;

public class AvadroidDaoImpl extends MultiThreadedApplicationAdapter
{

    public void generateNPC(String itemID, String cid, String npc_avatarID, String type, String avatarId)
    {
        LocalDateTime localDateTime = LocalDateTime.now();
        // set localDatetime to CST
         localDateTime = localDateTime.plusHours(6);

        try(Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);

            switch (type) {
                case "cat" -> {
                    ctx.insertInto(AI).set(AI.CID, cid).set(AI.OWNERID, avatarId).set(AI.AVATAR_ID, npc_avatarID).set(AI.ITEM_ID, itemID).set(AI.CONFIGSTRING, Pet.catConfig).set(AI.DATECREATED, localDateTime).execute();
                    ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.NPC_ID, npc_avatarID).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).execute();
                }
                case "dog" ->
                {
                    ctx.insertInto(AI).set(AI.CID, cid).set(AI.OWNERID, avatarId).set(AI.AVATAR_ID, npc_avatarID).set(AI.ITEM_ID, itemID).set(AI.CONFIGSTRING, Pet.dogConfig).set(AI.DATECREATED, localDateTime).execute();
                    ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.NPC_ID, npc_avatarID).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).execute();
                }
                case "female" ->
                {
                    ctx.insertInto(AI).set(AI.CID, cid).set(AI.OWNERID, avatarId).set(AI.AVATAR_ID, npc_avatarID).set(AI.ITEM_ID, itemID).set(AI.CONFIGSTRING, Avatars.AdvNPCFemaleConfig).set(AI.DATECREATED, localDateTime).execute();
                    ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.NPC_ID, npc_avatarID).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).execute();
                }
                case "male" ->
                {
                    ctx.insertInto(AI).set(AI.CID, cid).set(AI.OWNERID, avatarId).set(AI.AVATAR_ID, npc_avatarID).set(AI.ITEM_ID, itemID).set(AI.CONFIGSTRING, Avatars.AdvNPCMaleConfig).set(AI.DATECREATED, localDateTime).execute();
                    ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.NPC_ID, npc_avatarID).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).execute();
                }
                case "adv_female" ->
                {
                    ctx.insertInto(AI).set(AI.CID, cid).set(AI.OWNERID, avatarId).set(AI.AVATAR_ID, npc_avatarID).set(AI.ITEM_ID, itemID).set(AI.CONFIGSTRING, Avatars.AdvNPCFemaleConfig).set(AI.DATECREATED, localDateTime).execute();
                    ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.NPC_ID, npc_avatarID).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).execute();
                }
                case "adv_male" ->
                {
                    ctx.insertInto(AI).set(AI.CID, cid).set(AI.OWNERID, avatarId).set(AI.AVATAR_ID, npc_avatarID).set(AI.ITEM_ID, itemID).set(AI.CONFIGSTRING, Avatars.AdvNPCMaleConfig).set(AI.DATECREATED, localDateTime).execute();
                    ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.NPC_ID, npc_avatarID).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).execute();
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public Ai getNPC(String avatarId)
    {
        Ai npc = new Ai();
        try(Connection connection = ConnectionConfiguration.getConnection())
        {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.select().from(AI).where(AI.AVATAR_ID.eq(avatarId)).fetch().forEach(result ->
            {
                ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(result.get(AI.OWNERID))).fetch().forEach(result2 ->
                npc.setOwnerId(result.get(AI.OWNERID)));
                npc.setAvatar_id(result.get(AI.AVATAR_ID));
                npc.setConfig(result.get(AI.CONFIGSTRING));
                npc.setCid(result.get(AI.CID));
                npc.setGender(result.get(AI.GENDER));
                npc.setSnapshotPostfix(result.get(AI.SNAPSHOTPOSTFIX));
                npc.setHeadPostfix(result.get(AI.HEADPOSTFIX));
                npc.setFirstName(result.get(AI.FIRSTNAME));
                npc.setLastName(result.get(AI.LASTNAME));
                npc.setBio(result.get(AI.MOTTO));
            });
        } catch (SQLException e)
        {
            throw new RuntimeException(e);
        }

        return npc;
    }

    //Make this better, I know this is bad...
    protected void setActions(String aid, ArrayList<Map<String, Object>> actions, String item_id) throws SQLException {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM ai, items, avatar_items, scripts, ai_wearing WHERE ai.avatar_id=? AND ai.item_id = ? AND ai_wearing.avatar_id=ai.avatar_id AND ai_wearing.item_id = avatar_items.item_id AND items.model_id=avatar_items.model_id AND scripts.path = items.use_path;");
            preparedStatement.setString(1, aid);
            preparedStatement.setString(2, item_id);
            resultSet = preparedStatement.executeQuery();
            avatarsDao.setActions(actions, resultSet, aid);
        }
        catch (SQLException e)
        {
            throw new RuntimeException(e);
        }
        finally
        {
            if (resultSet != null) resultSet.close();
            if (preparedStatement != null) preparedStatement.close();
            if (connection != null) connection.close();
        }

    }

    public void setSharedNPC(IScope scope, String itemID, String NPC_avatarID)
    {
        Ai npc = getNPC(NPC_avatarID);
        createSharedObject(scope, "Avatar." + NPC_avatarID, false);
        ISharedObject avatar = getSharedObject(scope, "Avatar." + NPC_avatarID);
        ISharedObject item = getSharedObject(scope, "Item." + itemID);
        try
        {
            avatar.acquire();
            avatar.beginUpdate();
            avatar.setAttribute("cid", npc.getCid());
            avatar.setAttribute("uid", npc.getOwner_id());
            shared_aiAttr(npc, avatar);

            avatar.setAttribute("lastName", npc.getLastName());
            avatar.setAttribute("nameInstance", 1);
            avatar.setAttribute("bio", npc.getBio());
            avatar.setAttribute("gold", null);
//            avatar.setAttribute("adminControl", true);
            avatar.setAttribute("config", npc.getConfig());
            avatar.setAttribute("animationState", "stopped");
            avatar.setAttribute("speedScale", 1);
            avatar.setAttribute("bounds", "NaN,NaN,NaN,NaN,NaN,NaN");
            avatar.setAttribute("speechBubble", 0xFFFFFF);
            ArrayList<Map<String, Object>> actionList = new ArrayList<>();
            setActions(NPC_avatarID, actionList, itemID);
            avatar.setAttribute("actions", actionList);
            avatar.setAttribute("alertFilter", 1);
            avatar.setAttribute("widget", "");
            avatar.setAttribute("animation", "Idle");
            avatar.setAttribute("item", "");
            avatar.setAttribute("widgetIcon", "");
            avatar.setAttribute("dirtySnapshot", false);
            avatar.setAttribute("dnd", false);
            avatar.setAttribute("afk", false);
            String config = CompressionUtil.uncompress(npc.getConfig());
            if (config.contains("pets/designs/cat_design.xml")) {
                avatar.setAttribute("model", "pets/body/base/cat/cat.xml");
            } else if (config.contains("pets/designs/dog_design.xml")) {
                avatar.setAttribute("model", "pets/body/base/dog/dog.xml");
            }
            else
                avatar.setAttribute("model", "avatars/body/base/unisex/avatar.xml");
            avatar.setAttribute("blocking", true);
            avatar.setAttribute("gridActive", true);

            // NPC stuff
            ArrayList<ObjectMap<Object, Object>> needsList = new ArrayList<>();
            ArrayList<ObjectMap<Object, Object>> needEffects = new ArrayList<>();
            ArrayList<ObjectMap<Object, Object>> relationshipsWithAvatars = new ArrayList<>();
            ArrayList<ObjectMap<Object, Object>> relationshipsWithItems = new ArrayList<>();
            ArrayList<ObjectMap<Object, Object>> moodList = new ArrayList<>();

            avatar.setAttribute("needs", null);
            avatar.setAttribute("needEffects", null);
            avatar.setAttribute("relationshipsWithAvatars", null);
            avatar.setAttribute("relationshipsWithItems", null);
            avatar.setAttribute("mood", null);
            avatar.setAttribute("pos", item.getAttribute("pos") );
            avatar.endUpdate();
        } catch (IOException | SQLException e) {
            throw new RuntimeException(e);
        }
    }

    static void shared_aiAttr(Ai npc, ISharedObject avatar) {
        AvatarsDaoImpl.sharedAttrs(npc, avatar);
    }

    public void spawn(IScope roomScope, String npcAID, String itemID )
    {
        Ai npc = getNPC(npcAID);
        Spaces space = SpacesDaoImpl.selectById(Integer.parseInt(roomScope.getName()));
        ISharedObject avatars = getSharedObject(roomScope, "Avatars");
        ISharedObject avatar = getSharedObject(roomScope, "Avatar." + npcAID);

        ObjectMap<Object, Object> amap = new ObjectMap<>();
        amap.put("cid", npc.getCid());
        amap.put("uid", npcAID);
        avatars.setAttribute(npcAID, amap);
        avatars.setDirty(npcAID);
        setSharedNPC(roomScope, itemID, npcAID);
    }

    public void dismiss(IScope roomScope, String npcAID, String itemID )
    {
        // get the Avatars Shared Object and remove npcAID from it
        Ai npc = getNPC(npcAID);

        //Get item SharedObject
        ISharedObject npcavatar = getSharedObject(roomScope, "Avatar." + npcAID);
        ISharedObject avatars = getSharedObject(roomScope, "Avatars");
        ISharedObject itemSO = getSharedObject(roomScope, "Item." + itemID);
        ISharedObject items = getSharedObject(roomScope, "Items");
        ISharedObject itemsC = getSharedObject(roomScope, "Items.Controller");
        if (npcavatar != null) {
            npcavatar.acquire();
            npcavatar.beginUpdate();
            avatars.setAttribute("disposeAttempted", true);
            npcavatar.endUpdate();
//            npcavatar.close();
//            npcavatar.release();
//            avatars.beginUpdate();
            avatars.setDirty(npcAID);
            avatars.removeAttribute(npcAID);
//            Object[] infoResult = new Object[] {notificationMessage(0, npc.getFirstName() + " " + npc.getLastName() + " has left.", false, new Date(), "whispers")};
//            avatars.sendMessage("onChat", List.of(infoResult));
//            avatars.endUpdate();
        }
//        if (!itemsC.isAcquired())
//            itemsC.acquire();
//        itemsC.sendMessage("waken", List.of(new Object[]{itemID}));
        items.setDirty(itemID);
        itemSO.setDirty("actions");
        itemSO.removeAttribute("actions");
        itemSO.setAttribute("actions", new ArrayList<>());
        itemSO.setDirty("actions");

    }

}
