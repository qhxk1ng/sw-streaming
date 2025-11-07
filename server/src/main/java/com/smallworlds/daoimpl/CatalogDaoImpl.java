package com.smallworlds.daoimpl;

import com.smallworlds.catalog.category.external.amf.result.CatalogCategoryResult;
import com.smallworlds.entities.Spaces;
import com.smallworlds.entities.avatar.Avatars;
import com.smallworlds.entities.catalog.categories;
import com.smallworlds.entities.catalog.item_entries;
import com.smallworlds.entity.catalog.entry.dao.data.Entry;
import com.smallworlds.entity.space.core.dao.data.Space;
import com.smallworlds.entity.space.model.SpacePanelItem;
import com.smallworlds.util.ConnectionConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.types.UInteger;
import org.jooq.types.ULong;
import org.red5.io.utils.ObjectMap;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

import static com.smallworlds.db.api.Tables.*;

public class CatalogDaoImpl {
    public static ArrayList<Object> getCategories(String type) {
        ArrayList<Object> catalogCategory = new ArrayList<>();
        final Object[][] children = {null};

        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ctx.select().from(CATALOG_CATEGORIES).where(CATALOG_CATEGORIES.TYPE.eq(type)).and(CATALOG_CATEGORIES.ACTIVE.eq(Byte.valueOf(String.valueOf(1)))).orderBy(CATALOG_CATEGORIES.ORDERINDEX).fetch().forEach(record -> {
                Byte manual = record.getValue(CATALOG_CATEGORIES.ISMANUALLYCONTROLLED);
                boolean isManual = manual != null && manual == 1;
                Byte hasSeparator = record.getValue(CATALOG_CATEGORIES.HASSEPARATOR);
                boolean isSeparated = hasSeparator != null && hasSeparator == 1;
                Byte orderIndex = record.getValue(CATALOG_CATEGORIES.SORTSBYORDERINDEX);
                boolean sortOIndex = orderIndex != null && orderIndex == 1;
                Byte alpha = record.getValue(CATALOG_CATEGORIES.SORTSALPHABETICALLY);
                boolean sortAlpha = alpha != null && alpha == 1;
                Byte pop = record.getValue( CATALOG_CATEGORIES.ISCONTROLLEDBYPOPULARITY);
                boolean isPop = pop != null && pop == 1;
                Byte active = record.getValue(CATALOG_CATEGORIES.ACTIVE);
                boolean isActive = active != null && active == 1;
               if (record.getValue(CATALOG_CATEGORIES.CHILDREN) != null && record.getValue(CATALOG_CATEGORIES.PARENTID) == null) {
                   String[] catIds = record.getValue(CATALOG_CATEGORIES.CHILDREN).split(",");
                    children[0] = new Object[catIds.length];
                     Arrays.sort(catIds, Comparator.comparing(o -> ctx.select().from(CATALOG_CATEGORIES).where(CATALOG_CATEGORIES.ID.eq(ULong.valueOf(Integer.parseInt(o)))).fetch().get(0).getValue(CATALOG_CATEGORIES.ORDERINDEX)));
                     for (int i = 0; i < catIds.length; i++) {
                        if (!ctx.select().from(CATALOG_CATEGORIES).where(CATALOG_CATEGORIES.ID.eq(ULong.valueOf(Integer.parseInt(catIds[i])))).and(CATALOG_CATEGORIES.ACTIVE.eq(Byte.valueOf(String.valueOf(1)))).fetch().isEmpty()) {
                            children[0][i] = ctx.select().from(CATALOG_CATEGORIES).where(CATALOG_CATEGORIES.ID.eq(ULong.valueOf(Integer.parseInt(catIds[i])))).fetch().get(0).intoMap();
                        }
                     }
// if entire content of array is null
                         for (Object o : children[0]) {
                             if (o == null) {
                                 //remove o from children
                                    children[0] = Arrays.stream(children[0]).filter(Objects::nonNull).toArray();
                             }
                         }
                         catalogCategory.add(new CatalogCategoryResult(
                                 record.getValue(CATALOG_CATEGORIES.ORDERINDEX),
                                 record.getValue(CATALOG_CATEGORIES.ICONURL),
                                 isManual,
                                 //if the array is null
                                  children[0],
                                 isSeparated,
                                 record.getValue(CATALOG_CATEGORIES.TYPE),
                                 sortOIndex,
                                 sortAlpha,
                                 String.valueOf(record.getValue(CATALOG_CATEGORIES.ID)),
                                 String.valueOf(record.getValue(CATALOG_CATEGORIES.PARENTID)),
                                 record.getValue(CATALOG_CATEGORIES.NAME),
                                 isPop,
                                 isActive,
                                 record.getValue(CATALOG_CATEGORIES.PARENTNAME)
                         ));

               }
               else if (record.getValue(CATALOG_CATEGORIES.CHILDREN) == null && record.getValue(CATALOG_CATEGORIES.PARENTID) == null)
               {

                    catalogCategory.add(new CatalogCategoryResult(
                       record.getValue(CATALOG_CATEGORIES.ORDERINDEX),
                       record.getValue(CATALOG_CATEGORIES.ICONURL),
                       isManual,
                       new Object[]{},
                       isSeparated,
                       record.getValue(CATALOG_CATEGORIES.TYPE),
                       sortOIndex,
                       sortAlpha,
                       String.valueOf(record.getValue(CATALOG_CATEGORIES.ID)),
                       String.valueOf(record.getValue(CATALOG_CATEGORIES.PARENTID)),
                       record.getValue(CATALOG_CATEGORIES.NAME),
                       isPop,
                       isActive,
                       record.getValue(CATALOG_CATEGORIES.PARENTNAME)
                    ));
               }
            });
            return catalogCategory;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new ArrayList<>();
    }

    public static ArrayList<Object> getSpacesForCategory(String categoryId, String avatarId) {
        ArrayList<Object> spaces = new ArrayList<>();
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            ObjectMap<Object,Object> spaceMap = new ObjectMap<>();
            spaceMap.put("isPopular", Objects.requireNonNull(ctx.select().from(CATALOG_CATEGORIES).where(CATALOG_CATEGORIES.ID.eq(ULong.valueOf(categoryId))).fetchOne()).getValue(CATALOG_CATEGORIES.ISCONTROLLEDBYPOPULARITY));
            if (spaceMap.get("isPopular").equals(Byte.valueOf(String.valueOf(1))))
            {
                ctx.select().from(ONLINEUSERS).where(ONLINEUSERS.ONLINE.eq(Byte.valueOf(String.valueOf(1)))).and(ONLINEUSERS.LOCAL.eq(Byte.valueOf(String.valueOf(0)))).stream().map(
                        record -> {

                            spaceMap.put("spaceId", record.getValue(ONLINEUSERS.SPACE_ID));
                            return spaceMap;
                        }
                ).forEach(
                        record -> {
                            resp(avatarId, spaces, ctx, spaceMap);
                        }
                );
            }
            else {
                ctx.select().from(CATALOG_SPACE_ENTRIES).where(CATALOG_SPACE_ENTRIES.CATEGORYID.eq(ULong.valueOf(categoryId))).orderBy(CATALOG_SPACE_ENTRIES.ORDERINDEX).stream().map(
                        record -> {
                            spaceMap.put("spaceId", record.getValue(CATALOG_SPACE_ENTRIES.SPACEID));
                            return spaceMap;
                        }
                ).forEach(
                        record -> {
                            resp(avatarId, spaces, ctx, spaceMap);
                        }
                );
            }
            // remove any of the same spaceId
            if (spaces.size() > 1) {
                for (int i = 0; i < spaces.size(); i++) {
                    for (int j = i + 1; j < spaces.size(); j++) {
                        if (Objects.equals(((SpacePanelItem) spaces.get(i)).id, ((SpacePanelItem) spaces.get(j)).id)) {
                            spaces.remove(j);
                        }
                    }
                }
            }

            return spaces;

        } catch (SQLException e) {
            e.printStackTrace();
//            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    public static void resp(String avatarId, ArrayList<Object> spaces, DSLContext ctx, ObjectMap<Object, Object> spaceMap) {
        Spaces space = Objects.requireNonNull(ctx.select().from(AVATAR_SPACES).where(AVATAR_SPACES.ID.eq(ULong.valueOf(String.valueOf(spaceMap.get("spaceId"))))).and(AVATAR_SPACES.SHOWINPLACEPANEL.eq(Byte.valueOf(String.valueOf(1)))).fetchOne()).into(Spaces.class);
        Avatars avi = Objects.requireNonNull(ctx.select().from(AVATARS).where(AVATARS.AVATAR_ID.eq(space.getAvatar_id())).fetchOne()).into(Avatars.class);

        spaces.add(
                new SpacePanelItem(
                        space.getLastPurchasedTokens(),
                        null, // avatar details aka bio not used
                        space.getName(),
                        space.getAvatar_id(),
                        space.getModel_price_tokens(),
                        "1", //TODO Add to database this
                        null, // votes is no longer
                        space.getAccessControl(),
                        avi.getFirstName(),
                        avi.getLastName(),
                        space.getType(),
                        String.valueOf(space.getId()),
                        space.getDesc(),
                        space.getLastPurchasedAmount(),
                        space.getSalePriceTokens(),
                        !ctx.select().from(SPACE_FAVORITES).where(SPACE_FAVORITES.SPACE_ID.eq(ULong.valueOf(String.valueOf(space.getId())))).and(SPACE_FAVORITES.AVATAR_ID.eq(avatarId)).fetch().isEmpty(),
                        ctx.fetchCount(ctx.select().from(ONLINEUSERS).where(ONLINEUSERS.SPACE_ID.eq(ULong.valueOf(String.valueOf(space.getId())))).and(ONLINEUSERS.ONLINE.eq((byte) 1))),
                        space.getSpaceThumbnailSource(),
                        String.valueOf(space.getModelId()),
                        space.getSpaceSnapShotSource(),
                        space.getForSale(),
                        space.getIcon(),
                        String.valueOf(space.getOwner_id()),
                        space.getModel_price(),
                        space.getSalePriceGold(),
                        null,
                        new Space()
                )
        );
    }

    public static ArrayList<Object> getAllActiveCategories() {
        return new ArrayList<>();
    }

    public static ArrayList<Entry> getActiveEntriesForCategory(String categoryId) {
        ArrayList<Entry> entries = new ArrayList<>();
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            categories category = ctx.select().from(CATALOG_CATEGORIES).where(CATALOG_CATEGORIES.ID.eq(ULong.valueOf(categoryId))).fetch().get(0).into(categories.class);
// check if join fails
            @NotNull Result<Record> join = ctx.select().from(CATALOG_ITEM_ENTRIES).join(ITEMS).on(ITEMS.MODEL_ID.eq(CATALOG_ITEM_ENTRIES.MODELID)).where(CATALOG_ITEM_ENTRIES.CATEGORYID.eq(ULong.valueOf(categoryId))).fetch();
            if (join.isEmpty())
                join = ctx.select().from(CATALOG_ITEM_ENTRIES).where(CATALOG_ITEM_ENTRIES.CATEGORYID.eq(ULong.valueOf(categoryId))).fetch();
            join.forEach(
                    record ->
                    {
                        entries.add(
                                new Entry(
                                        record.getValue(CATALOG_ITEM_ENTRIES.ID).toString(),
                                        null,null,
                                        record.getValue(CATALOG_ITEM_ENTRIES.CATEGORYID).toString(),
                                        record.getValue(CATALOG_ITEM_ENTRIES.CATEGORYNAME),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_ICON),
                                        record.getValue(CATALOG_ITEM_ENTRIES.ORDERINDEX),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? String.valueOf(UInteger.valueOf(String.valueOf(record.getValue(CATALOG_ITEM_ENTRIES.CP)))) : record.getValue(CATALOG_ITEM_ENTRIES.MODELID).toString(),
                                        record.getValue(CATALOG_ITEM_ENTRIES.CP),
                                        Boolean.parseBoolean(String.valueOf(record.getValue(CATALOG_ITEM_ENTRIES.DISCOUNTED))),
                                        Boolean.parseBoolean(String.valueOf(record.getValue(CATALOG_ITEM_ENTRIES.ACTIVE))),
                                        new Date(),
                                        new Date(),
                                        record.getValue(CATALOG_ITEM_ENTRIES.TYPE),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.SALEPRICEGOLD), "0") ? String.valueOf(10) : record.getValue(CATALOG_ITEM_ENTRIES.SALEPRICEGOLD),
                                        record.getValue(CATALOG_ITEM_ENTRIES.SHAREDISCOUNT),
                                        record.getValue(CATALOG_ITEM_ENTRIES.QUANTITY),
                                        record.getValue(CATALOG_ITEM_ENTRIES.REPEATTIME),
                                        (Double.parseDouble(record.getValue(CATALOG_ITEM_ENTRIES.SALEPRICEGOLD)) == 0) ? 10 : Double.parseDouble(record.getValue(CATALOG_ITEM_ENTRIES.SALEPRICEGOLD)),
                                        !Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") && Boolean.parseBoolean(String.valueOf(record.getValue(ITEMS.MODEL_PREMIUM_ONLY))),
                                        new Date(),
                                        new Date(),
                                        0,
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null :  record.getValue(ITEMS.MODEL_PRICE_TOKENS),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C")  ? record.getValue(CATALOG_ITEM_ENTRIES.CP).intValue() / 20 + " " + record.getValue(CATALOG_ITEM_ENTRIES.CATEGORYNAME) + " (" + record.getValue(CATALOG_ITEM_ENTRIES.CP) + " Citizen Points)" : record.getValue(ITEMS.MODEL_DESC),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_CID),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_SOURCE),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_ICON),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_DESC),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null :  record.getValue(ITEMS.MODEL_DESC),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_DETAILS),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null :  record.getValue(ITEMS.MODEL_ALLOWEDCOUNT),
                                        new Object[0],
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_TAGS),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_PRICE_GOLD),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_PRICE_TOKENS),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_ALLOWEDCOUNT),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C") ? null : record.getValue(ITEMS.MODEL_MIN_XPLEVEL),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "B"),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "standard"),
                                        Objects.equals(record.getValue(CATALOG_ITEM_ENTRIES.TYPE), "C")
                                )
                        );
                    }
            );
            return entries;

        } catch (SQLException e) {
            e.printStackTrace();
    }
        return new ArrayList<>();
    }

    public static item_entries getItemEntry(String entryId) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            return ctx.select().from(CATALOG_ITEM_ENTRIES).where(CATALOG_ITEM_ENTRIES.ID.eq(ULong.valueOf(entryId))).fetch().get(0).into(item_entries.class);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
