package com.smallworlds.daoimpl;

import com.smallworlds.SwmsCore;
import com.smallworlds.db.api.tables.AvatarItems;
import com.smallworlds.db.api.tables.records.AvatarItemsRecord;
import com.smallworlds.db.api.tables.records.ItemsRecord;
import com.smallworlds.entities.Items;
import com.smallworlds.entity.catalog.entry.external.amf.result.ActiveEntryResult;
import com.smallworlds.entity.item.model.Model;
import com.smallworlds.entity.model.search.dao.data.ItemAvailability;
import com.smallworlds.listeners.itemListener;
import com.smallworlds.messaging.rso.models.SharedArrayCollectionItem;
import com.smallworlds.swds.avatar;
import com.smallworlds.util.ConnectionConfiguration;
import org.jooq.*;
import org.jooq.Record;
import org.jooq.impl.DSL;
import org.jooq.types.UInteger;
import org.jooq.types.ULong;
import org.red5.io.utils.ObjectMap;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.Red5;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.so.ISharedObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Date;

import static com.smallworlds.db.api.Tables.*;
import static com.smallworlds.util.ConnectionConfiguration.LOCAL;
import static java.sql.Types.NULL;

public class ItemsDaoImpl extends MultiThreadedApplicationAdapter {
    private static final Logger log = LoggerFactory.getLogger(SwmsCore.class);
    ISharedObject items = null;
    //    ISharedObject itemData = null;
    private ArrayList<ObjectMap<Object, Object>> actions;


    public static List<Map<String, Object>> getSearchableItems() {
        List<Map<String, Object>> arr = new ArrayList<>();
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            Result<Record> result = ctx.select().from(ITEMS).fetch();
            for (Record r : result) {
                Map<String, Object> model = new HashMap<>();
                model.put("id", r.getValue(ITEMS.MODEL_ID).toString());
                model.put("desc", r.get(ITEMS.MODEL_DESC));
                model.put("tags", r.getValue(ITEMS.MODEL_TAGS));
                model.put("type", "item");
                model.put("source", r.getValue(ITEMS.MODEL_SOURCE));
                model.put("premiumOnly", Boolean.getBoolean(r.getValue(ITEMS.MODEL_PREMIUM_ONLY).toString()));
                model.put("cid", r.getValue(ITEMS.MODEL_CID));
                model.put("details", r.getValue(ITEMS.MODEL_DETAILS));
                model.put("priceTokens", (r.getValue(ITEMS.MODEL_PRICE_TOKENS) == null) ? 10 : r.getValue(ITEMS.MODEL_PRICE_TOKENS).intValue());
                model.put("priceGold", (r.getValue(ITEMS.MODEL_PRICE_GOLD) == null) ? 10 : r.getValue(ITEMS.MODEL_PRICE_GOLD).intValue());
                model.put("icon", r.getValue(ITEMS.MODEL_ICON));
                model.put("accessControl", "A");
                model.put("moveControl", "C");
                model.put("editControl", "C");
                model.put("minXPLevel", r.getValue(ITEMS.MODEL_MIN_XPLEVEL));
                model.put("quantity", -1);

                Map<String, Object> item = new HashMap<>();
                item.put("model", model);
                arr.add(item);
            }
        } catch (SQLException e) {
            log.error("Error getting items", e);
        }
        return arr;
    }

    public static ArrayList<ItemAvailability> getAvailabilityInfo(Object[] modelIds) {
        ArrayList<ItemAvailability> arr = new ArrayList<>();
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            for (Object modelId : modelIds) {

                Result<Record> result = ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(UInteger.valueOf(modelId.toString()))).fetch();
                for (Record r : result) {
                    Result<Record> itemEntry = ctx.select().from(CATALOG_ITEM_ENTRIES).where(CATALOG_ITEM_ENTRIES.MODELID.eq(UInteger.valueOf(modelId.toString()))).fetch();
                    arr.add(new ItemAvailability(
                            r.getValue(ITEMS.MODEL_ID).toString(),
                            null, // original tokens
                            null, // original gold
                            null, // sale discount
                            (!itemEntry.isEmpty()) ? getEntry(r.getValue(ITEMS.MODEL_ID)) : null, // catalog entry
                            (!itemEntry.isEmpty()) ? r.getValue(ITEMS.MODEL_PRICE_TOKENS) : null, // tokens
                            (!itemEntry.isEmpty()) ? -1 : null, // quantity
                            (!itemEntry.isEmpty()) ? r.getValue(ITEMS.MODEL_PRICE_GOLD) : null, // gold
                            (!itemEntry.isEmpty()) ? "C" : "NA-U", // type
                            (!itemEntry.isEmpty()) ? String.valueOf(r.getValue(ITEMS.MODEL_ID)) : "0"//  id
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("Error getting items", e);
        }
        return arr;
    }

    private static ActiveEntryResult getEntry(UInteger value) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            Result<Record> itemEntry = ctx.select().from(CATALOG_ITEM_ENTRIES).where(CATALOG_ITEM_ENTRIES.MODELID.eq(value)).fetch();
            for (Record entry : itemEntry) {
                Result<Record> items = ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(entry.getValue(CATALOG_ITEM_ENTRIES.MODELID))).fetch();
                for (Record item : items) {
                    return new ActiveEntryResult(
                            item.getValue(ITEMS.MODEL_ICON),
                            item.getValue(ITEMS.MODEL_DESC),
                            0, // allowedCount
                            null, // child entry names
                            0, // original gold
                            entry.getValue(CATALOG_ITEM_ENTRIES.ORDERINDEX), // orderIndex
                            null, // expiryDate
                            item.getValue(ITEMS.MODEL_TAGS), // tags
                            item.getValue(ITEMS.MODEL_CID), // CID
                            true, // single item entry
                            0, // original tokens
                            false,
                            entry.getValue(CATALOG_ITEM_ENTRIES.SHAREDISCOUNT), // shareDiscount
                            item.get(ITEMS.MODEL_PRICE_TOKENS), // priceTokens
                            null, //children
                            false, // isBundleEntry
                            entry.getValue(CATALOG_ITEM_ENTRIES.ID).toString(), // id
                            item.getValue(ITEMS.MODEL_SOURCE), // modelSource
                            item.getValue(ITEMS.MODEL_DESC), // name
                            (entry.getValue(CATALOG_ITEM_ENTRIES.SALEPRICEGOLD) != null) ? Integer.parseInt(entry.getValue(CATALOG_ITEM_ENTRIES.SALEPRICEGOLD)) : 10, // priceGold
                            entry.getValue(CATALOG_ITEM_ENTRIES.QUANTITY), // quantity
                            false, // vipOnly
                            null, // totalTime
                            null // timeRemaining
                    );
                }
            }
        } catch (SQLException e) {
            log.error("Error getting items", e);
        }
        return new ActiveEntryResult();
    }

    public static ArrayList<Model> getModels(String tag) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ArrayList<Model> models = new ArrayList<>();
            for (Record record : ctx.select().from(ITEMS).where(ITEMS.MODEL_TAGS.like("%" + tag + "%")).fetch()) {
                models.add(new Model(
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
                ));
            }
            return models;
        }
        catch (SQLException e) {
            log.error("Error getting items", e);
        }
        return null;
    }

    public void getItemsFromSpace(IScope roomScope, String id, boolean roomStart) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            if (Red5.getConnectionLocal().getScope() == roomScope) {
                items = getSharedObject(roomScope, "Items");
                Result<Record> result = ctx.select().from(AVATAR_ITEMS).join(ITEMS).on(AVATAR_ITEMS.MODEL_ID.eq(ITEMS.MODEL_ID)).join(AVATARS).on(AVATAR_ITEMS.AVATAR_ID.eq(AVATARS.AVATAR_ID)).where(AVATAR_ITEMS.SPACE_ID.eq(ULong.valueOf(id))).fetch();
                for (Record r : result) {
                    if (!items.hasAttribute(r.getValue(AVATAR_ITEMS.ITEM_ID))) {
                        SharedArrayCollectionItem item = new SharedArrayCollectionItem(r.getValue(AVATAR_ITEMS.ITEM_ID), r.getValue(ITEMS.MODEL_CID));
//                        items.setAttributes(item);
                        items.setAttribute(r.getValue(AVATAR_ITEMS.ITEM_ID), item);
                        items.setDirty(r.getValue(AVATAR_ITEMS.ITEM_ID));
                    }
                }
                if (items != null) {
//                            this.getItemsFromID(roomScope, resultSet.getString("item_id"));
//                        }
//                    if (!items.isAcquired())
//                        items.acquire();
                    for (String key : items.getAttributes().keySet()) {
//                                if (items.getAttribute(key) != resultSet.getString("item_id")) {
//                                    items.setDirty(key);
//                                    items.removeAttribute(key);
////                                    items.clear();
//                                    // get rid of this key
//
//                                }
                        //isNPC

                        this.getItemsFromID(roomScope, key, roomStart);
//

                    }


                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addItem(IScope roomScope, int spaceId, String itemId, Double x, Double y, Double z,
                        Double angle, String bounds, Byte gridActive) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.SPACE_ID, ULong.valueOf(spaceId)).set(AVATAR_ITEMS.SPACE_ANGLE, angle).set(AVATAR_ITEMS.SPACE_BOUNDS, bounds).set(AVATAR_ITEMS.SPACE_X, x).set(AVATAR_ITEMS.SPACE_Y, y).set(AVATAR_ITEMS.SPACE_Z, z).set(AVATAR_ITEMS.GRIDACTIVE, gridActive).where(AVATAR_ITEMS.ITEM_ID.eq(itemId)).execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeItem(String id) {
//        Items item = new Items();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
//        ResultSet resultSet = null;
//    	items = getSharedObject( roomScope, "Items");

//    	this.roomScope = roomScope;
        try {

            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("UPDATE avatar_items,items SET avatar_items.forSale='N',avatar_items.price=null,avatar_items.priceTokens=null,avatar_items.space_id=null, items.gridActive=null,avatar_items.space_angle=null,avatar_items.space_bounds=null,avatar_items.space_x=null,avatar_items.space_y=null,avatar_items.space_z=null, avatar_items.parentItemID=null WHERE avatar_items.item_id=?;");
            preparedStatement.setString(1, id);
            preparedStatement.executeUpdate();
            log.debug("Item {} removed successfully", id);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(connection, preparedStatement);
        }
    }

    static void close(Connection connection, PreparedStatement preparedStatement) {
        if (preparedStatement != null) {
            try {
                preparedStatement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


    //	@Override
    public void getItemFromID(IScope roomScope, String item_id) {
//        Items item = new Items();
//        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        createSharedObject(roomScope, "Item." + item_id, true);
        ISharedObject itemData = getSharedObject(roomScope, "Item." + item_id);
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ObjectMap<Object, Object> posmap = new ObjectMap<>();

//            preparedStatement = connection.prepareStatement("SELECT * FROM avatar_items, items, avatars WHERE avatar_items.item_id=? AND items.model_id=avatar_items.model_id AND avatar_items.avatar_id = avatars.avatar_id");
            ctx.select().from(AVATAR_ITEMS, ITEMS, AVATARS).where(AVATAR_ITEMS.ITEM_ID.eq(item_id)).and(ITEMS.MODEL_ID.eq(AVATAR_ITEMS.MODEL_ID)).and(AVATARS.AVATAR_ID.eq(AVATAR_ITEMS.AVATAR_ID)).forEach(
                    r -> getItems(r, posmap, roomScope)
            );

            itemData.addSharedObjectListener(new itemListener(item_id));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getItemsFromID(IScope roomScope, String item_id, boolean roomStart) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            boolean fetchItems;
            ISharedObject itemData = getSharedObject(roomScope, "Item." + item_id);

            if (itemData == null) {
                initSharedObject(roomScope, "Item." + item_id, true);
                itemData = getSharedObject(roomScope, "Item." + item_id);
                // need to fetch items
//                itemData = getSharedObject(roomScope, "Item." + item_id);
                fetchItems = true;
                if (roomStart && isNPC(item_id)) {
                    itemData.removeAttribute("actions");
                    itemData.setAttribute("actions", new ArrayList<>());
                    itemData.setDirty("actions");
                }
            } else {
                fetchItems = false;
            }

            if (!itemData.isAcquired())
                itemData.acquire();

            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);

            ctx.select().from(AVATAR_ITEMS).join(ITEMS).on(AVATAR_ITEMS.MODEL_ID.eq(ITEMS.MODEL_ID)).join(AVATARS).on(AVATAR_ITEMS.AVATAR_ID.eq(AVATARS.AVATAR_ID)).where(AVATAR_ITEMS.ITEM_ID.eq(item_id)).fetch().forEach(
                    r -> {
                        if (fetchItems) {
                            ObjectMap<Object, Object> posmap = new ObjectMap<>();
                            getItems(r, posmap, roomScope);
                        }
                    });
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    private void fetchItems(ResultSet resultSet, ObjectMap<Object, Object> posmap, ISharedObject itemData) throws SQLException {
        //TODO fix this clear to check the persisted storage with one DB query rather than clearing the entire item each time a space is loaded.
//        itemData.wait();
        itemData.beginUpdate();
        itemData.setAttribute("cid", resultSet.getString("model_cid"));
        itemData.setAttribute("uid", resultSet.getString("item_id"));
        itemData.setAttribute("bounds", resultSet.getString("space_bounds"));
        itemData.setAttribute("ownerId", resultSet.getString("user_id"));
        itemData.setAttribute("avatarId", resultSet.getString("avatar_id"));

        itemData.setAttribute("edit", resultSet.getString("edit"));
        if (itemData.hasAttribute("angle"))
            itemData.removeAttribute("angle");
        itemData.setAttribute("angle", resultSet.getFloat("space_angle"));
        itemData.setAttribute("move", resultSet.getString("move"));
        itemData.setAttribute("access", resultSet.getString("access"));
        itemData.setAttribute("model", resultSet.getString("model_source"));
        itemData.setAttribute("parentItemId", resultSet.getString("parentItemID"));
        itemData.setAttribute("bounds", resultSet.getString("space_bounds"));
        // Purchasable Entity
        itemData.setAttribute("lastPurchasedAmount", resultSet.getInt("item_last_purchased_amount"));
        itemData.setAttribute("lastPurchasedTokens", resultSet.getInt("item_last_purchased_tokens"));

        if (itemData.hasAttribute("configXML")) {
            if (!itemData.getAttribute("configXML").equals(resultSet.getString("item_config"))) {
                itemData.removeAttribute("configXML");
                itemData.setAttribute("configXML", resultSet.getNString("item_config"));
            }
        } else
            itemData.setAttribute("configXML", resultSet.getNString("item_config"));

        itemData.setAttribute("gateState", resultSet.getString("state"));
        itemData.setAttribute("animation", resultSet.getString("animation"));
        itemData.setAttribute("adminControl", true);
        itemData.setAttribute("iconPostfix", resultSet.getString("iconPostfix"));
        itemData.setAttribute("interactable", resultSet.getBoolean("interactable"));
//        itemData.setAttribute("interactable", true);

        // (TODO GIFTS) giftedBy (avatar id), giftModel, giftOpenDate, thumbPostfix, fname, lname
//        itemData.setAttribute("resetTime", 0);

//        if (resultSet.getString("model_cid").equals("com.smallworlds.entity.item.WidgetItem"))
//            itemData.setAttribute("resetTime", resultSet.getDouble("resetTime"));
//        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
//        itemData.setAttribute("resetTime", timestamp.getTime());
//        else
//            itemData.setAttribute("resetTime", null);
        itemData.setAttribute("forSale", resultSet.getString("forSale"));
        itemData.setAttribute("price", resultSet.getInt("price"));
        itemData.setAttribute("priceTokens", resultSet.getInt("priceTokens"));
        itemData.setAttribute("counters", resultSet.getNString("counters"));
//        itemData.setAttribute("counters", "");
        // GIFTING
        if (resultSet.getString("giftOpenDate") != null) {
            itemData.setAttribute("giftModel", resultSet.getString("giftWrapModel_source"));
            itemData.setAttribute("giftedBy", resultSet.getString("item_gifted_by_avatar"));
            itemData.setAttribute("giftOpenDate", resultSet.getString("giftOpenDate"));
            itemData.setAttribute("fname", AvatarsDaoImpl.getAvatarByIdString(resultSet.getString("item_gifted_by_avatar"), AVATARS.FIRSTNAME));
            itemData.setAttribute("lname", AvatarsDaoImpl.getAvatarByIdString(resultSet.getString("item_gifted_by_avatar"), AVATARS.LASTNAME));
            itemData.setAttribute("thumbPostfix", AvatarsDaoImpl.getAvatarByIdString(resultSet.getString("item_gifted_by_avatar"), AVATARS.HEADPOSTFIX));
        } else {
            itemData.setAttribute("fname", null);
            itemData.setAttribute("lname", null);
            itemData.setAttribute("thumbPostfix", null);
        }

        posmap.put("x", resultSet.getFloat("space_x"));
        posmap.put("z", resultSet.getFloat("space_z"));
        posmap.put("y", resultSet.getFloat("space_y"));
//        itemData.setAttribute("pos", posmap);
        if (itemData.hasAttribute("pos")) {
            ObjectMap<Object, Object> pos = (ObjectMap<Object, Object>) itemData.getAttribute("pos");
            float x = Float.parseFloat(pos.get("x").toString());
            float y = Float.parseFloat(pos.get("y").toString());
            float z = Float.parseFloat(pos.get("z").toString());

            Object x2 = resultSet.getFloat("space_x");
            Object y2 = posmap.get("y");
            Object z2 = posmap.get("z");

            if (!x2.toString().contentEquals(Float.toString(x)) || !y2.toString().contentEquals(Float.toString(y)) || !z2.toString().contentEquals(Float.toString(z))) {
                itemData.removeAttribute("pos");
                itemData.setAttribute("pos", posmap);
            }
//                    if ( Double.parseDouble(x.toString())!= resultSet.getFloat("space_x") ||  Double.parseDouble(y.toString()) != resultSet.getFloat("space_y") || Double.parseDouble( z.toString()) != resultSet.getFloat("space_z"))
        } else
            itemData.setAttribute("pos", posmap);
        itemData.setAttribute("gridActive", resultSet.getBoolean("gridActive"));
        if (itemData.hasAttribute("dirty"))
            itemData.removeAttribute("dirty");
        itemData.endUpdate();

//        itemData.setDirty(true);
//        itemData.setDirty("pos");


//        itemData.release();
//        itemData.notify();


    }

    public Items getModelFromModelId(int id) {

        try (Connection connection = ConnectionConfiguration.getConnection()) {
            Items item = new Items();
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            // query the model id
            Result<Record> result = ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(UInteger.valueOf(id))).fetch();
            item.setModel_id(result.get(0).getValue("model_id", Integer.class));
            item.setModel_source(result.get(0).getValue("model_source", String.class));
            item.setModel_tags(result.get(0).getValue("model_tags", String.class));
            item.setModel_price_gold(result.get(0).getValue("model_price_gold", BigDecimal.class));
            item.setModel_price_tokens(result.get(0).getValue("model_price_tokens", Long.class));
            item.setItem_cid(result.get(0).getValue("model_cid", String.class));
            return item;


        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Items getModelFromId(String id) {
        Items item = new Items();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;


        try {

            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM avatar_items, items WHERE avatar_items.item_id= ? AND items.model_id=avatar_items.model_id;");
            preparedStatement.setString(1, id);
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                item.setItem_cid(resultSet.getString("model_cid"));
                item.setItem_id(resultSet.getString("item_id"));
                item.setModel_source(resultSet.getString("model_source"));
                item.setModel_tags(resultSet.getString("model_tags"));
                item.setModel_price_gold(resultSet.getBigDecimal("model_price_gold"));
                item.setModel_price_tokens(resultSet.getLong("model_price_tokens"));
                item.setModel_id(resultSet.getInt("model_id"));
                item.setItem_config(resultSet.getNString("item_config"));
                item.setPrice(resultSet.getBigDecimal("price"));
                item.setPriceTokens(resultSet.getBigDecimal("priceTokens"));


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
            close(connection, preparedStatement);
        }

        return item;
    }

    public void updateItems(String key, Object value, String itemID) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            ISharedObject items = getSharedObject(Red5.getConnectionLocal().getScope(), "Items");
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            switch (key) {
                case "pos" -> {
                    Map<String, Double> posmap = (Map<String, Double>) value;
                    ctx.update(AVATAR_ITEMS)
                            .set(AVATAR_ITEMS.SPACE_X, posmap.get("x"))
                            .set(AVATAR_ITEMS.SPACE_Y, posmap.get("y"))
                            .set(AVATAR_ITEMS.SPACE_Z, posmap.get("z"))
                            .where(AVATAR_ITEMS.ITEM_ID.eq(itemID))
                            .execute();
                }
                case "angle" -> ctx.update(AVATAR_ITEMS)
                        .set(AVATAR_ITEMS.SPACE_ANGLE, Double.valueOf(String.valueOf(value)))
                        .where(AVATAR_ITEMS.ITEM_ID.eq(itemID))
                        .execute();
                case "gridActive" -> ctx.update(AVATAR_ITEMS)
                        .set(AVATAR_ITEMS.GRIDACTIVE, Byte.valueOf(String.valueOf(value)))
                        .where(AVATAR_ITEMS.ITEM_ID.eq(itemID))
                        .execute();
                case "interactable" ->
                    // value is true or false, convert to 1 or 0
                        ctx.update(AVATAR_ITEMS)
                                .set(AVATAR_ITEMS.INTERACTABLE, Byte.valueOf(String.valueOf((boolean) value ? 1 : 0)))
                                .where(AVATAR_ITEMS.ITEM_ID.eq(itemID))
                                .execute();
                case "animation" -> ctx.update(AVATAR_ITEMS)
                        .set(AVATAR_ITEMS.ANIMATION, (String) value)
                        .where(AVATAR_ITEMS.ITEM_ID.eq(itemID))
                        .execute();
                case "gateState" -> ctx.update(AVATAR_ITEMS)
                        .set(AVATAR_ITEMS.STATE, (String) value)
                        .where(AVATAR_ITEMS.ITEM_ID.eq(itemID))
                        .execute();
                case "parentItemId" -> ctx.update(AVATAR_ITEMS)
                        .set(AVATAR_ITEMS.PARENTITEMID, (String) value)
                        .where(AVATAR_ITEMS.ITEM_ID.eq(itemID))
                        .execute();

            }
//            items.acquire();
//            items.setDirty(itemID);
//            items.release();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateItemsConfig(int uid, String sessionId, IScope roomScope, String itemID, String config) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ISharedObject items = getSharedObject(roomScope, "Items");
        ISharedObject item = getSharedObject(roomScope, "Item." + itemID);
        ISharedObject itemsC = getSharedObject(roomScope, "Items.Controller");
        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("UPDATE avatar_items, sessions SET item_config= ? WHERE item_id = ? AND sessions.user_id = ? AND sessions.SWSID = ?");
            preparedStatement.setObject(1, config, Types.NVARCHAR);
            preparedStatement.setString(2, itemID);
            preparedStatement.setInt(3, uid);
            preparedStatement.setString(4, sessionId);
            preparedStatement.executeUpdate();
            if (!item.isAcquired() && !items.isAcquired() && !itemsC.isAcquired()) {
                item.acquire();
                items.acquire();
//                itemsC.acquire();
            }
//            String uncompressXML = uncompress(config);
//            if (uncompressXML.contains("resetTime"))
//            {
//                // find resetTime value resetTime=".." stop at /> get the .. value
//                String resetTime = uncompressXML.substring(uncompressXML.indexOf("resetTime") + 11, uncompressXML.indexOf("\"/>"));
//               item.setAttribute("resetTime", resetTime);
//                updateItems("resetTime", resetTime, itemID);
//            }
//            itemsC.sendMessage("waken", List.of(new Object[]{itemID}));

            Timestamp timestamp = new Timestamp(System.currentTimeMillis());
//            item.setAttribute("resetTime", timestamp.getTime());
//            updateItems("resetTime", timestamp.getTime(), itemID);
//            item.setDirty("resetTime");
            items.setDirty(itemID);
//            new java.util.Timer(true).schedule(
//                    new java.util.TimerTask() {
//                        @Override
//                        public void run() {
            item.setAttribute("configXML", config);
            item.setDirty("configXML");
//                        }
//                    }, 1000
//            );

            if (itemsC.isAcquired())
                itemsC.release();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(connection, preparedStatement);
        }
    }

    public void updateItemsSecurity(IScope roomScope, String itemID, String use, String move, String edit) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ISharedObject item = getSharedObject(roomScope, "Item." + itemID);
        ISharedObject itemsC = getSharedObject(roomScope, "Items.Controller");
        ISharedObject items = getSharedObject(roomScope, "Items");
        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("UPDATE avatar_items SET avatar_items.access = ?, avatar_items.move = ?, avatar_items.edit = ? WHERE avatar_items.item_id = ?");
            preparedStatement.setObject(1, use, Types.VARCHAR);
            preparedStatement.setObject(2, move, Types.VARCHAR);
            preparedStatement.setObject(3, edit, Types.VARCHAR);
            preparedStatement.setString(4, itemID);
            preparedStatement.executeUpdate();
            if (!item.isAcquired())
                item.acquire();
            if (!itemsC.isAcquired())
                itemsC.acquire();
            if (!items.isAcquired())
                items.acquire();
            itemsC.sendMessage("waken", List.of(new Object[]{itemID}));

            items.setDirty(itemID);


//            item.removeAttribute("resetTime");
//            item.setDirty("resetTime");
//            item.setAttribute("resetTime", new Date());

//            item.setDirty("resetTime");

            itemsC.setAttribute("waken", itemID);
            itemsC.setDirty("waken");
            item.beginUpdate();
//            item.removeAttribute("access");
//            item.setDirty("access");
//            item.removeAttribute("move");
//            item.setDirty("move");
            item.setAttribute("move", move);
//            item.setDirty("move");
//            item.removeAttribute("edit");
//            item.setDirty("edit");
            item.setAttribute("edit", edit);
//            item.setDirty("edit");
            item.setAttribute("access", use);
//            item.setDirty("access");
            item.endUpdate();
//            item.setDirty("move");

            item.release();
//            itemsC.sendMessage("waken", List.of(new Object[]{}));
            items.release();
            itemsC.release();


//            item.notify();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(connection, preparedStatement);
        }
    }

    public String getScriptPath(Integer modelId) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM items, scripts WHERE items.model_id = ? AND scripts.path = items.use_path");
            preparedStatement.setInt(1, modelId);
            resultSet = preparedStatement.executeQuery();

            return resultSet.getString("use_path");
//            item.notify();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(connection, preparedStatement);
        }
        return null;
    }

    public List<ObjectMap<Object, Object>> getItemActions(String models) {
        Items item = new Items();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        //convert models to list
        List<String> modelsList = new ArrayList<String>(Arrays.asList(models.split(",")));

        // parse string delimited by ","
        // add ' ' to each item

        String[] items = models.split(",");
        StringBuilder sb = new StringBuilder();
        for (String item1 : items) {
            sb.append("'").append(item1).append("'").append(",");
        }
        String itemList = sb.toString();
        itemList = itemList.substring(0, itemList.length() - 1);

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < modelsList.size(); i++) {
            builder.append("?,");
        }

        String placeHolders = builder.deleteCharAt(builder.length() - 1).toString();

        List<ObjectMap<Object, Object>> actionList = new ArrayList<>();

        try {


            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM items, scripts WHERE items.model_id IN (" + placeHolders + ") AND scripts.path = items.use_path");
            int index = 1;
            for (String o : modelsList) {
                preparedStatement.setObject(index++, o);
            }
            //remove first and last char from setString to remove ' '
//            preparedStatement.setString(1, itemList.substring(0, itemList.length() - 1).replace("'", ""));
            // preparedStatement.setObject(1, itemList, Types.VARCHAR);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                ObjectMap<Object, Object> data = new ObjectMap<>();
                data.put("modelId", resultSet.getInt("model_id"));
                data.put("modelClassId", resultSet.getString("model_cid"));
                data.put("modelSource", resultSet.getString("model_source"));
                data.put("modelDesc", resultSet.getString("model_desc"));
                data.put("modelTags", resultSet.getString("model_tags"));
                data.put("consumable", resultSet.getString("model_tags").contains("consumable"));
                data.put("cooldown", resultSet.getBoolean("coolDown"));
                data.put("duration", resultSet.getBoolean("duration"));
                data.put("id", resultSet.getInt("model_id"));
                data.put("clientUrl", resultSet.getString("use_path"));
                data.put("attributes", resultSet.getString("action_attributes"));
                data.put("attributesSecondary", resultSet.getString("action_attributes_secondary"));
                data.put("itemConfig", "");
                data.put("success", true);
                actionList.add(data);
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
            close(connection, preparedStatement);
        }

        return actionList;
    }

    public static ObjectMap<Object, Object> parameters(Object obj) {
        ObjectMap<Object, Object> map = new ObjectMap<>();
        for (Field field : obj.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                map.put(field.getName(), field.get(obj));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return map;
    }


    public boolean isInSpace(String itemID, Object avatarId) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Object spaceID = null;

        try {

            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT space_id FROM avatar_items WHERE avatar_items.item_id=? AND avatar_items.avatar_id = ?");
            preparedStatement.setString(1, itemID);
            preparedStatement.setObject(2, avatarId, Types.VARCHAR);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                spaceID = resultSet.getObject("space_id");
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
            close(connection, preparedStatement);
        }
        return spaceID != null;
    }

    public boolean isInUse(String itemID, String avatarId) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            // if exists
            AvatarsDaoImpl avi = new AvatarsDaoImpl();
            if (avi.isNPCAvatar(avatarId))
                return ctx.fetchExists(ctx.select().from(AI_WEARING).where(AI_WEARING.ITEM_ID.eq(itemID).and(AI_WEARING.AVATAR_ID.eq(avatarId))));
            else
                return ctx.fetchExists(ctx.select().from(AVATAR_WEARING).where(AVATAR_WEARING.ITEM_ID.eq(itemID).and(AVATAR_WEARING.AVATAR_ID.eq(avatarId))));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void setActionList(ArrayList<ObjectMap<Object, Object>> actionList) {
        this.actions = actionList;
    }


    public Map<String, Object> addToActions(String itemID, String avatarId, int uid, boolean guns, String itemConfig, Object pos, boolean success, Map<String, Object> actionData) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Map<String, Object> data = new HashMap<>();
        Map<String, Object> actions = new HashMap<>();
        AvatarsDaoImpl avi = new AvatarsDaoImpl();

        try {
            connection = ConnectionConfiguration.getConnection();
            if (guns) {
                if (avi.isNPCAvatar(avatarId)) {
                    preparedStatement = connection.prepareStatement("SELECT * FROM ai, items, avatar_items, scripts WHERE ai.avatar_id=? AND items.model_id = ?  AND scripts.path = items.use_path");
                    preparedStatement.setObject(1, avatarId, Types.VARCHAR);
                    preparedStatement.setObject(2, itemID, Types.VARCHAR);
                }
                else {
                    preparedStatement = connection.prepareStatement("SELECT * FROM  items, avatar_items, scripts WHERE avatar_items.item_id = ? AND items.model_id=avatar_items.model_id AND scripts.path = items.use_path;");
                    preparedStatement.setObject(1, itemID, Types.VARCHAR);
                }

            } else if (itemID.isEmpty()){
                //npc only
//                int modelID = Integer.parseInt(actionData.get("modelID").toString());
                // get model id from itemid
                int modelID = getModelFromId(itemID).getModel_id();
                if (!avi.isNPCAvatar(avatarId))
                    preparedStatement = connection.prepareStatement("SELECT * FROM avatars, items, scripts WHERE avatars.avatar_id=? AND items.model_id = ? AND scripts.path = items.use_path;");
                preparedStatement = connection.prepareStatement("SELECT * FROM ai, items, scripts WHERE ai.avatar_id=? AND items.model_id = ? AND scripts.path = items.use_path");
                preparedStatement.setObject(1, avatarId, Types.VARCHAR);
                preparedStatement.setObject(2, modelID, Types.INTEGER);
            } else {
                if (avi.isAvatar(avatarId)) {
                    preparedStatement = connection.prepareStatement("SELECT * FROM avatars, users, items, avatar_items, scripts, user_groups WHERE avatars.avatar_id=? AND users.id=? AND avatar_items.item_id = ? AND items.model_id=avatar_items.model_id AND scripts.path = items.use_path AND user_groups.id = users.primaryGroupId;");
                    preparedStatement.setObject(1, avatarId, Types.VARCHAR);
                    preparedStatement.setObject(2, uid, Types.INTEGER);
                    preparedStatement.setObject(3, itemID, Types.VARCHAR);
                } else {
                    preparedStatement = connection.prepareStatement("SELECT * FROM ai, items, avatar_items, scripts WHERE ai.avatar_id=? AND avatar_items.item_id = ? AND items.model_id=avatar_items.model_id AND scripts.path = items.use_path");
                    preparedStatement.setObject(1, avatarId, Types.VARCHAR);
                    preparedStatement.setObject(2, itemID, Types.VARCHAR);
                }

            }
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {

                setDataActionMap(resultSet, data, avatarId, itemConfig, pos, actionData);

                setActionMap(resultSet, data, actions, success, resultSet.getString("OnFnc"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (resultSet != null) {
                try {
                    resultSet.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            close(connection, preparedStatement);


        }
        return actions;
    }

    public ObjectMap<Object, Object> getModel(String itemID, Object avatarId) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ObjectMap<Object, Object> data = new ObjectMap<>();

        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT * FROM avatars, users, items, avatar_items, scripts, user_groups WHERE avatars.avatar_id=? AND users.id=? AND avatar_items.item_id = ? AND avatar_items.avatar_id =avatars.avatar_id AND items.model_id=avatar_items.model_id AND scripts.path = items.use_path AND user_groups.id = users.primaryGroupId;");
            preparedStatement.setObject(1, avatarId, Types.VARCHAR);
            preparedStatement.setObject(2, avatarId, Types.VARCHAR);
            preparedStatement.setObject(3, itemID, Types.VARCHAR);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
//                setDataActionMap(resultSet, data);

                setModelData(resultSet, data);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (resultSet != null) {
                try {
                    resultSet.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            close(connection, preparedStatement);
        }
        return data;
    }

    static void setDataActionMap(ResultSet resultSet, Map<String, Object> data, Object aid, String itemConfig, Object pos, Map<String, Object> actionData) throws SQLException {
        data.put("initModelName", resultSet.getString("model_desc"));
//        if (resultSet.getInt("avatar_id") == 0)

        // TODO person who casted the spell ?
        // does avatar_id exist from resultSet?
//        if (resultSet.getString("avatar_id") != null)
            data.put("initAvatarId", resultSet.getString("avatar_id"));
//        else
//            data.put("initAvatarId", aid);

//        data.put("initAvatarId", aid);

        //AI
        if (actionData != null) {
            ObjectMap<Object, Object> ai = new ObjectMap<>();
            ai.put("avatarId", getNPCAvatarId(resultSet.getString("item_id")));
            ai.putAll(actionData);
            data.put("ai", ai);
        }
//


        data.put("initModelSource", resultSet.getString("model_source"));
        data.put("initModelClassId", resultSet.getString("model_cid"));
        // TODO person who got hit?
        if (!Objects.equals(String.valueOf(aid), resultSet.getString("avatar_id"))) {
            data.put("initId", aid);
            data.put("pos", pos);
            data.put("hasHit", true);
            data.put("targetId", aid);
        } else {
            data.put("initId", resultSet.getString("item_id"));
        }
        if (itemConfig != null)
            data.put("initItemConfig", itemConfig);
        else
            data.put("initItemConfig", resultSet.getNString("item_config"));
        data.put("initModelId", resultSet.getInt("model_id"));
        data.put("attributes", resultSet.getString("action_attributes"));
        data.put("attributesSecondary", resultSet.getString("action_attributes_secondary"));


    }

    static void setActionMap(ResultSet resultSet, Map<String, Object> data, Map<String, Object> actions, boolean success, String key) throws SQLException {
        actions.put("tags", resultSet.getString("model_tags"));
        actions.put("id", resultSet.getString("item_id"));
        if (resultSet.getString("model_tags").contains("useable") && !resultSet.getString("model_tags").contains("reusable") || resultSet.getString("model_tags").contains("edible") && !resultSet.getString("model_tags").contains("rare") || resultSet.getString("model_tags").matches(".*pickup.*")) {
            actions.put("consumable", true); // This is only used for items that disappear (magic)
        }
//        actions.put("duration", 200);
        actions.put("verb", "use");
        actions.put("data", data);
        actions.put("script", resultSet.getString("use_path"));
        actions.put("success", success);
        actions.put("duration", 200);
        if (resultSet.getString("model_tags").contains("action_wearable_toggle"))
            actions.put("cooldown", 3);
        else if (resultSet.getString("model_tags").contains("action_consumable_target") || resultSet.getString("model_tags").contains("edible") || resultSet.getString("model_tags").contains("useable") || resultSet.getString("model_tags").contains("reusable"))
            actions.put("cooldown", 10);
        else
            actions.put("cooldown", 5);
        actions.put("period", 4.0);
        actions.put("rate", 2);
        actions.put("key", key);
        actions.put("time", new Date());
    }

    static void setModelData(ResultSet resultSet, ObjectMap<Object, Object> data) throws SQLException {
        data.put("id", resultSet.getInt("model_id"));
        data.put("desc", resultSet.getString("model_desc"));
        data.put("tags", resultSet.getString("model_tags"));
        data.put("type", "item");
        data.put("source", resultSet.getString("model_source"));
        data.put("premiumOnly", resultSet.getBoolean("model_premium_only"));
        data.put("cid", resultSet.getString("model_cid"));
        data.put("details", resultSet.getString("model_details"));
        data.put("icon", resultSet.getString("model_icon"));

    }

    public ArrayList<ObjectMap<Object, Object>> getActionList() {
        return actions;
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

    public void updateItemUse(String itemID, String avatarId, boolean value) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            AvatarsDaoImpl avi = new AvatarsDaoImpl();
            if (avi.isNPCAvatar(avatarId) && value)
                ctx.insertInto(AI_WEARING).set(AI_WEARING.AVATAR_ID, avatarId).set(AI_WEARING.ITEM_ID, itemID).execute();
            else if (avi.isNPCAvatar(avatarId) && !value)
                ctx.delete(AI_WEARING).where(AI_WEARING.AVATAR_ID.eq(avatarId)).execute();
            else if (!avi.isNPCAvatar(avatarId) && value)
                ctx.insertInto(AVATAR_WEARING).set(AVATAR_WEARING.AVATAR_ID, avatarId).set(AVATAR_WEARING.ITEM_ID, itemID).set(AVATAR_WEARING.CREATED_AT, LocalDateTime.now()).set(AVATAR_WEARING.UPDATED_AT, LocalDateTime.now()).execute();
            else
                ctx.delete(AVATAR_WEARING).where(AVATAR_WEARING.AVATAR_ID.eq(avatarId)).and(AVATAR_WEARING.ITEM_ID.eq(itemID)).execute();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateNPCItemUse(String itemID, String avatarId, boolean value) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            // insert avatar wearing table
            if (value)
                ctx.insertInto(AI_WEARING).set(AI_WEARING.AVATAR_ID, avatarId).set(AI_WEARING.ITEM_ID, itemID).set(AI_WEARING.CREATED_AT, LocalDateTime.now()).set(AI_WEARING.UPDATED_AT, LocalDateTime.now()).execute();
            else
                ctx.delete(AI_WEARING).where(AI_WEARING.AVATAR_ID.eq(avatarId)).and(AI_WEARING.ITEM_ID.eq(itemID)).execute();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateItemsSale(IScope roomScope, Object itemID, Object forSale, Object currency, Object price) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        boolean priceG = false;
        boolean priceT = false;
        boolean reset = false;
        boolean modelSale = false;
        Object modelPriceGold = null;
        Object modelPriceTokens = null;


        ISharedObject item = getSharedObject(roomScope, "Item." + itemID);
        ISharedObject items = getSharedObject(roomScope, "Items.Controller");
        ISharedObject allItems = getSharedObject(roomScope, "Items");

        try {
            connection = ConnectionConfiguration.getConnection();
//            if (!item.isAcquired())
//                item.acquire();
//            if(!allItems.isAcquired())
//                allItems.acquire();

            if (forSale.equals("Y")) {
                //MODEL SALE
                preparedStatement = connection.prepareStatement("SELECT * FROM items, avatar_items WHERE avatar_items.item_id = ? AND avatar_items.model_id = items.model_id");
                preparedStatement.setObject(1, itemID, Types.VARCHAR);
                resultSet = preparedStatement.executeQuery();
                while (resultSet.next()) {
//                    if (currency.equals("gold"))

                    modelPriceGold = resultSet.getInt("model_price_gold");
                    modelPriceTokens = resultSet.getInt("model_price_tokens");
                    modelSale = true;
                }

                preparedStatement = connection.prepareStatement("UPDATE avatar_items SET avatar_items.forSale = ?, avatar_items.price = ?, avatar_items.priceTokens = ? WHERE avatar_items.item_id = ?");
                preparedStatement.setObject(1, forSale, Types.VARCHAR);
                preparedStatement.setObject(2, modelPriceGold);
                preparedStatement.setObject(3, modelPriceTokens);
                preparedStatement.setObject(4, itemID, Types.VARCHAR);
                preparedStatement.executeUpdate();

            } else if (forSale.equals("I")) {
                if (currency.equals("gold"))
                    priceG = true;
                if (currency.equals("tokens"))
                    priceT = true;
            } else if (forSale.equals("N")) {
                // set price to null, gold and tokens
                reset = true;
//                price = null;
            }
            if (priceG) {
                preparedStatement = connection.prepareStatement("UPDATE avatar_items SET avatar_items.forSale = ?, avatar_items.price = ? WHERE avatar_items.item_id = ?");
                preparedStatement.setObject(1, forSale, Types.VARCHAR);
                preparedStatement.setObject(2, price);
                preparedStatement.setObject(3, itemID, Types.VARCHAR);
                preparedStatement.executeUpdate();
            }
            if (priceT) {
                preparedStatement = connection.prepareStatement("UPDATE avatar_items SET avatar_items.forSale = ?, avatar_items.priceTokens = ? WHERE avatar_items.item_id = ?");
                preparedStatement.setObject(1, forSale, Types.VARCHAR);
                preparedStatement.setObject(2, price);
                preparedStatement.setObject(3, itemID, Types.VARCHAR);
                preparedStatement.executeUpdate();
            }
            if (reset) {
                preparedStatement = connection.prepareStatement("UPDATE avatar_items SET avatar_items.forSale = ?, avatar_items.price = ?, avatar_items.priceTokens = ? WHERE avatar_items.item_id = ?");
                preparedStatement.setObject(1, forSale, Types.VARCHAR);
                preparedStatement.setObject(2, price);
                preparedStatement.setObject(3, price);
                preparedStatement.setObject(4, itemID, Types.VARCHAR);
                preparedStatement.executeUpdate();
            }

            allItems.setDirty(String.valueOf(itemID));

            if (!items.isAcquired())
                items.acquire();
            items.sendMessage("waken", List.of(new Object[]{itemID}));
//            items.setAttribute("waken",itemID);
//            items.setDirty("waken");
            item.removeAttribute("forSale");
            item.setDirty("forSale");
            item.setAttribute("forSale", forSale);
            item.setDirty("forSale");
            if (priceG) {
//                item.removeAttribute("price");
                item.setAttribute("price", price);
                item.removeAttribute("priceTokens");
                item.setDirty("price");
                item.setDirty("priceTokens");
            }
            if (priceT) {
//                item.removeAttribute("priceTokens");
                item.removeAttribute("price");
                item.setAttribute("priceTokens", price);
                item.setDirty("priceTokens");
                item.setDirty("price");
            }

            if (modelSale) {
//                item.removeAttribute("priceTokens");
//                item.removeAttribute("price");
                item.setAttribute("priceTokens", modelPriceTokens);
                item.setAttribute("price", modelPriceGold);
                item.setDirty("priceTokens");
                item.setDirty("price");
//                item.setDirty("forSale");

            }
            if (reset) {
                item.removeAttribute("priceTokens");
                item.removeAttribute("price");
                item.setDirty("priceTokens");
                item.setDirty("price");
                //negative infinity
                item.setAttribute("price", NULL);
                item.setAttribute("priceTokens", NULL);
                item.setDirty("priceTokens");
                item.setDirty("price");//


            }

//            item.setDirty("forSale");
//            item.setDirty("price");
//            item.setDirty("priceTokens");

//            item.notifyAll();
//            item.setDirty("forSale");
////            if (priceG != null)
//                item.setDirty("price");
////            if (priceT != null)
//                item.setDirty("priceTokens");

            if (items.isAcquired())
                items.release();
//            item.notifyAll();
//            allItems.release();
//            item.release();

//            item.notify();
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
            close(connection, preparedStatement);
        }
    }

    public static String getItemAttributes(String itemID) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        String attributes = "";
        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT action_attributes FROM items, avatar_items WHERE avatar_items.item_id = ? AND items.model_id = avatar_items.model_id");
            preparedStatement.setObject(1, itemID, Types.VARCHAR);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next())
                attributes = resultSet.getString("action_attributes");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(connection, preparedStatement);
        }
        return attributes;
    }

    public static String getAttributeSecondary(String itemID) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        String attributes = "";
        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("SELECT action_attributes_secondary FROM items, avatar_items WHERE avatar_items.item_id = ? AND items.model_id = avatar_items.model_id");
            preparedStatement.setObject(1, itemID, Types.VARCHAR);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next())
                attributes = resultSet.getString("action_attributes_secondary");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(connection, preparedStatement);
        }
        return attributes;
    }

    public void removeFromInventory(String itemID, String avatarId) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        try {
            connection = ConnectionConfiguration.getConnection();
            preparedStatement = connection.prepareStatement("DELETE FROM avatar_items WHERE item_id = ? AND avatar_id = ?");
            preparedStatement.setObject(1, itemID, Types.VARCHAR);
            preparedStatement.setObject(2, avatarId, Types.VARCHAR);
            preparedStatement.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(connection, preparedStatement);
        }
    }

    public boolean isItem(String entity) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return ctx.selectCount().from(AvatarItems.AVATAR_ITEMS).where(AvatarItems.AVATAR_ITEMS.ITEM_ID.eq(entity)).fetchOne(0, int.class) > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean isItemInSpace(ULong spaceId, String itemId) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return ctx.selectCount().from(AvatarItems.AVATAR_ITEMS).where(AvatarItems.AVATAR_ITEMS.ITEM_ID.eq(itemId).and(AvatarItems.AVATAR_ITEMS.SPACE_ID.eq(spaceId))).fetchOne(0, int.class) > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isForSale(String entity) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return ctx.selectCount().from(AvatarItems.AVATAR_ITEMS).where(AvatarItems.AVATAR_ITEMS.ITEM_ID.eq(entity)).and(AvatarItems.AVATAR_ITEMS.FORSALE.eq("I")).fetchOne(0, int.class) > 0;
//            Result<Record> result = ctx.select().from(AVATAR_ITEMS).where(AVATAR_ITEMS.ITEM_ID.eq(entity)).fetch();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static String getNPCAvatarId(String itemID) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            if (ctx.fetchExists(AvatarItems.AVATAR_ITEMS, AvatarItems.AVATAR_ITEMS.ITEM_ID.eq(itemID))) {
                return ctx.select(AVATAR_ITEMS.NPC_ID).from(AVATAR_ITEMS).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).fetchOne(0, String.class);
            }
        } catch (Exception ignored) {

        }
        return null;
    }

    public static Object AItemById(String itemId, TableField<AvatarItemsRecord, String> field) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return Objects.requireNonNull(ctx.select().from(AVATAR_ITEMS).where(AVATAR_ITEMS.ITEM_ID.eq(itemId)).fetchOne()).get(field);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Object itemByModelId(UInteger modelId, TableField<ItemsRecord, String> field) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return Objects.requireNonNull(ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(modelId)).fetchOne()).get(field);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void unwrapItem(String itemId, String avatarId) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.update(AVATAR_ITEMS).setNull(AVATAR_ITEMS.GIFTWRAPMODEL_SOURCE).setNull(AVATAR_ITEMS.GIFTWRAPMODEL_ID).where(AVATAR_ITEMS.ITEM_ID.eq(itemId)).and(AVATAR_ITEMS.AVATAR_ID.eq(avatarId)).execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void purchaseModel(String avatarId, int user_id, int model_id, Object config, BigDecimal currency, BigDecimal quantity, Object base64Image, String currencyType) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            Object baseItemId = itemByModelId(UInteger.valueOf(model_id), ITEMS.BASEITEMID);

            String itemID = UUID.randomUUID().toString();
            for (int i = 0; i < quantity.intValue(); i++) {
                if (Objects.equals(currencyType, "T"))
                    ctx.insertInto(AVATAR_ITEMS, AVATAR_ITEMS.ITEM_ID, AVATAR_ITEMS.AVATAR_ID, AVATAR_ITEMS.USER_ID, AVATAR_ITEMS.MODEL_ID, AVATAR_ITEMS.ITEM_CONFIG, AVATAR_ITEMS.ITEM_LAST_PURCHASED_TOKENS, AVATAR_ITEMS.BASEITEMID, AVATAR_ITEMS.ITEM_COUNT, AVATAR_ITEMS.ITEM_LAST_PURCHASED_AMOUNT).values(itemID, avatarId, UInteger.valueOf(user_id), UInteger.valueOf(model_id), (config != null) ? config.toString() : "", currency.intValue(), baseItemId.toString(), 1, null).execute();
                else if (Objects.equals(currencyType, "G"))
                    ctx.insertInto(AVATAR_ITEMS, AVATAR_ITEMS.ITEM_ID, AVATAR_ITEMS.AVATAR_ID, AVATAR_ITEMS.USER_ID, AVATAR_ITEMS.MODEL_ID, AVATAR_ITEMS.ITEM_CONFIG, AVATAR_ITEMS.ITEM_LAST_PURCHASED_AMOUNT, AVATAR_ITEMS.BASEITEMID, AVATAR_ITEMS.ITEM_COUNT, AVATAR_ITEMS.ITEM_LAST_PURCHASED_TOKENS).values(itemID, avatarId, UInteger.valueOf(user_id), UInteger.valueOf(model_id), (config != null) ? config.toString() : "", currency.intValue(), baseItemId.toString(), 1, null).execute();
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void purchaseItem(BigDecimal price, Object avatarId, int uid, Object itemId, String currency) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            // transfer item to avatar
            ctx.update(AVATAR_ITEMS).set(AVATAR_ITEMS.AVATAR_ID, avatarId.toString()).set(AVATAR_ITEMS.USER_ID, UInteger.valueOf(uid)).where(AVATAR_ITEMS.ITEM_ID.eq(itemId.toString())).execute();
            if (Objects.equals(currency, "gold"))
                ctx.update(AVATAR_ITEMS).setNull(AVATAR_ITEMS.ITEM_LAST_PURCHASED_TOKENS).set(AVATAR_ITEMS.ITEM_LAST_PURCHASED_AMOUNT, price.intValue()).where(AVATAR_ITEMS.ITEM_ID.eq(itemId.toString())).execute();
            else if (Objects.equals(currency, "tokens"))
                ctx.update(AVATAR_ITEMS).setNull(AVATAR_ITEMS.ITEM_LAST_PURCHASED_AMOUNT).set(AVATAR_ITEMS.ITEM_LAST_PURCHASED_TOKENS, price.intValue()).where(AVATAR_ITEMS.ITEM_ID.eq(itemId.toString())).execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void getItems(Record r, ObjectMap<Object, Object> posmap, IScope roomScope) {
        ISharedObject itemData = getSharedObject(roomScope, "Item." + r.get(AVATAR_ITEMS.ITEM_ID), true);
        itemData.beginUpdate();
        itemData.setAttribute("cid", r.get(ITEMS.MODEL_CID));
        itemData.setAttribute("uid", r.get(AVATAR_ITEMS.ITEM_ID));
        itemData.setAttribute("bounds", r.get(AVATAR_ITEMS.SPACE_BOUNDS));
        itemData.setAttribute("ownerId", r.get(AVATAR_ITEMS.USER_ID));
        itemData.setAttribute("avatarId", r.get(AVATAR_ITEMS.AVATAR_ID));

        itemData.setAttribute("edit", r.get(AVATAR_ITEMS.EDIT));
        if (itemData.hasAttribute("angle"))
            itemData.removeAttribute("angle");
        itemData.setAttribute("angle", r.get(AVATAR_ITEMS.SPACE_ANGLE));
        itemData.setAttribute("move", r.get(AVATAR_ITEMS.MOVE));
        itemData.setAttribute("access", r.get(AVATAR_ITEMS.ACCESS));
        itemData.setAttribute("model", r.get(ITEMS.MODEL_SOURCE));
        itemData.setAttribute("parentItemId", r.get(AVATAR_ITEMS.PARENTITEMID));
        itemData.setAttribute("bounds", r.get(AVATAR_ITEMS.SPACE_BOUNDS));
        // Purchasable Entity
        itemData.setAttribute("lastPurchasedAmount", r.get(AVATAR_ITEMS.ITEM_LAST_PURCHASED_AMOUNT));
        itemData.setAttribute("lastPurchasedTokens", r.get(AVATAR_ITEMS.ITEM_LAST_PURCHASED_TOKENS));

        if (itemData.hasAttribute("configXML")) {
            if (!itemData.getAttribute("configXML").equals(r.get(AVATAR_ITEMS.ITEM_CONFIG))) {
                itemData.removeAttribute("configXML");
                itemData.setAttribute("configXML", r.get(AVATAR_ITEMS.ITEM_CONFIG));
            }
        } else
            itemData.setAttribute("configXML", r.get(AVATAR_ITEMS.ITEM_CONFIG));

        itemData.setAttribute("gateState", r.get(AVATAR_ITEMS.STATE));
        itemData.setAttribute("animation", r.get(AVATAR_ITEMS.ANIMATION));
        itemData.setAttribute("adminControl", true);
        itemData.setAttribute("iconPostfix", r.get(AVATAR_ITEMS.ICONPOSTFIX));
        itemData.setAttribute("interactable", r.get(AVATAR_ITEMS.INTERACTABLE));
        itemData.setAttribute("actions", new ArrayList<>());
//            itemData.setAttribute("resetTime", null);
        itemData.setAttribute("forSale", r.get(AVATAR_ITEMS.FORSALE));
        itemData.setAttribute("price", r.get(AVATAR_ITEMS.PRICE));
        itemData.setAttribute("priceTokens", r.get(AVATAR_ITEMS.PRICETOKENS));
        itemData.setAttribute("counters", r.get(AVATAR_ITEMS.COUNTERS));
        // GIFTING
        if (r.get(AVATAR_ITEMS.GIFTOPENDATE) != null) {
            itemData.setAttribute("giftModel", r.get(AVATAR_ITEMS.GIFTWRAPMODEL_SOURCE));
            itemData.setAttribute("giftedBy", r.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR));
            itemData.setAttribute("giftOpenDate", r.get(AVATAR_ITEMS.GIFTOPENDATE));
            itemData.setAttribute("fname", AvatarsDaoImpl.getAvatarByIdString(r.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR), AVATARS.FIRSTNAME));
            itemData.setAttribute("lname", AvatarsDaoImpl.getAvatarByIdString(r.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR), AVATARS.LASTNAME));
            itemData.setAttribute("thumbPostfix", AvatarsDaoImpl.getAvatarByIdString(r.get(AVATAR_ITEMS.ITEM_GIFTED_BY_AVATAR), AVATARS.HEADPOSTFIX));
        } else {
            itemData.setAttribute("fname", null);
            itemData.setAttribute("lname", null);
            itemData.setAttribute("thumbPostfix", null);
        }

        posmap.put("x", r.get(AVATAR_ITEMS.SPACE_X));
        posmap.put("z", r.get(AVATAR_ITEMS.SPACE_Z));
        posmap.put("y", r.get(AVATAR_ITEMS.SPACE_Y));
//        itemData.setAttribute("pos", posmap);
        if (itemData.hasAttribute("pos")) {
            ObjectMap<Object, Object> pos = (ObjectMap<Object, Object>) itemData.getAttribute("pos");
            float x = Float.parseFloat(pos.get("x").toString());
            float y = Float.parseFloat(pos.get("y").toString());
            float z = Float.parseFloat(pos.get("z").toString());

//            Object x2 = r.get(AVATAR_ITEMS.SPACE_X);
//            Object y2 = posmap.get("y");
//            Object z2 = posmap.get("z");
//            if (!x2.toString().contentEquals(Float.toString(x)) || !y2.toString().contentEquals(Float.toString(y)) || !z2.toString().contentEquals(Float.toString(z))) {
//                itemData.removeAttribute("pos");
//                itemData.setAttribute("pos", posmap);
//            }
        } else
            itemData.setAttribute("pos", posmap);
        itemData.setAttribute("gridActive", r.get(AVATAR_ITEMS.GRIDACTIVE));
        if (itemData.hasAttribute("dirty"))
            itemData.removeAttribute("dirty");
        itemData.endUpdate();
//        itemData.addSharedObjectListener(new itemListener(r.get(AVATAR_ITEMS.ITEM_ID)));
//        itemData.release();
    }

    public boolean isNPC(String itemID) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            //find avatar item and select model_id and then check the model_cid matches com.smallworlds.entity.item.ai.npc.NPCItem
            Record r = ctx.select().from(AVATAR_ITEMS).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).fetchOne();
            if (r != null) {
                String modelID = String.valueOf(r.get(AVATAR_ITEMS.MODEL_ID));
                Record r2 = ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(UInteger.valueOf(modelID))).fetchOne();
                if (r2 != null) {
                    String modelCID = r2.get(ITEMS.MODEL_CID);
                    if (modelCID.equals("com.smallworlds.entity.item.ai.npc.NPCItem"))
                        return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void createItem(String itemID, int count, Number modelID, String aid, String config, String config2, UInteger userID) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.insertInto(AVATAR_ITEMS, AVATAR_ITEMS.ITEM_ID, AVATAR_ITEMS.ITEM_COUNT, AVATAR_ITEMS.MODEL_ID, AVATAR_ITEMS.AVATAR_ID, AVATAR_ITEMS.ITEM_CONFIG, AVATAR_ITEMS.ITEM_ICON_POSTFIX, AVATAR_ITEMS.USER_ID)
                    .values(itemID, count, UInteger.valueOf(modelID.intValue()), aid, (Objects.equals(config, "null")) ? "" : config, (Objects.equals(config2, "null")) ? null : uploadIcon(config2, itemID, UUID.randomUUID().toString().substring(0, 10)), userID)
                    .execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //TODO  uploadIcon
    private String uploadIcon(String image, String itemID, String postfix) {
        String image2 = image.replace("data:image/png;base64,", "");
        image2 = image2.replace(" ", "+");

        String filename = "iconbmp_" + itemID + "_" + postfix + ".png";
        HashMap<String, Object> param = new HashMap<>();
        param.put("image", image2);
        param.put("filename", filename);
        String url = LOCAL + "/api/item/icon";
        avatar.postRequest(param, url);
        return postfix;
    }

    public void destroyItem(String itemID) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.deleteFrom(AVATAR_ITEMS).where(AVATAR_ITEMS.ITEM_ID.eq(itemID)).execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
}
}