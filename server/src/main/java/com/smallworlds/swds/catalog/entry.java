package com.smallworlds.swds.catalog;

import com.smallworlds.catalog.entry.external.amf.result.EntryPurchaseResult;
import com.smallworlds.daoimpl.CatalogDaoImpl;
import com.smallworlds.daoimpl.ItemsDaoImpl;
import com.smallworlds.daoimpl.UserDaoImpl;
import com.smallworlds.entities.Items;
import com.smallworlds.entities.User;
import com.smallworlds.entities.catalog.item_entries;
import com.smallworlds.entity.catalog.entry.dao.data.Entry;
import com.smallworlds.service.result.ListResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.TypedRecordSetResult;
import com.smallworlds.util.dsUtils;
import org.jooq.types.UInteger;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;

import static com.smallworlds.db.api.Tables.ITEMS;

public class entry extends MultiThreadedApplicationAdapter {
    public Object getSpacesForCategory(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 4)
        {
            if (dsUtils.invalidSession()) return new ServiceResult(false);
            String aid = dsUtils.aid();
            String categoryId = (String) params[1];
            ArrayList<Object> spaces = CatalogDaoImpl.getSpacesForCategory(categoryId, aid);
            return new TypedRecordSetResult(spaces);
        }
        return new ServiceResult(false);
    }

    public Object getActiveEntriesForCategory(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 2)
        {
            if (dsUtils.invalidSession()) return new ServiceResult(false);
            String categoryId = (String) params[1];
            ArrayList<Entry> entries = CatalogDaoImpl.getActiveEntriesForCategory(categoryId);
            return new ListResult(entries);

        }
        return new ServiceResult();
    }

    public Object purchaseEntry(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 8)
        {
            // init classes to use for DB queries, otherwise call static methods
            dsUtils ds = new dsUtils();
            UserDaoImpl updateUser = new UserDaoImpl();

            String entryId = String.valueOf(params[1]);
            double quantity = Double.parseDouble(String.valueOf(params[2]));
            String currency = String.valueOf(params[3]);
            String config = String.valueOf(params[5]);
            Object config2 = String.valueOf(params[6]);
//            String modelId = String.valueOf(params[7]);
            item_entries itemEntries = CatalogDaoImpl.getItemEntry(entryId);
            User user = dsUtils.getUser();

            assert itemEntries != null;
            Number modelId = itemEntries.getModelId();

            // CP Purchase
            if (Objects.equals(itemEntries.getType(), "C"))
            {
                // CP / CL LOGIC
                if (Objects.equals(currency, "gold"))
                {
                    goldCurr(updateUser, Double.parseDouble(String.valueOf(quantity)), itemEntries, user);
                }
                var cp = 0.0;
                var level = 0.0;
                if (Double.parseDouble(String.valueOf(quantity)) > 1)
                {
                    cp = Double.parseDouble(String.valueOf(itemEntries.getCp().doubleValue() * Double.parseDouble(String.valueOf(quantity))));
                }
                else {
                    cp = itemEntries.getCp().doubleValue();
                }
                level = cp / 20.0;
                updateUser.updateUserCP(user.getId(), BigDecimal.valueOf(cp));
                updateUser.updateUserCLevel(user.getId(), BigDecimal.valueOf(level));
                ds.updateBalances(true);
                return new EntryPurchaseResult(itemEntries.getId(), Double.parseDouble(String.valueOf(quantity)));
            }
            // Normal Item purchase
            ItemsDaoImpl itemDAO = new ItemsDaoImpl();
            String baseItemID = itemDAO.itemByModelId(UInteger.valueOf(itemEntries.getModelId().toString()), ITEMS.BASEITEMID).toString();
            // deduct currency
            if (Objects.equals(currency, "gold"))
            {
                goldCurr(updateUser, Double.parseDouble(String.valueOf(quantity)), itemEntries, user);
            }
            else if (Objects.equals(currency, "tokens"))
            {
                Items item = itemDAO.getModelFromModelId(itemEntries.getModelId().intValue());
                if (CatalogDaoImpl.getItemEntry(entryId) == null)
                {
                    Number price = 10;
                    updateUser.updateUserTokens(user.getId(), BigDecimal.valueOf(Long.parseLong(String.valueOf(price))));
                }
                else
                {
                    double price = Double.parseDouble(item.getModel_price_tokens().toString()) * Double.parseDouble(String.valueOf(quantity));
                    updateUser.updateUserTokens(user.getId(), BigDecimal.valueOf(Double.parseDouble(String.valueOf(price))));
                }
            }
            // create item
            String itemID = dsUtils.createGuid();
            // if quantity is more than 1, create multiple items
            Items item = itemDAO.getModelFromModelId(modelId.intValue());

            if (quantity > 1.0)
            {

                //does item.getModel_tags() contain stackable?
                if ( item.getModel_tags().contains("stackable") )
                {
                    itemDAO.createItem(itemID, (int) quantity, modelId, dsUtils.aid(), config, config2.toString(), UInteger.valueOf(user.getId()));
                }
                else {
                    for (int i = 0; i < quantity; i++) {
                        itemDAO.createItem(dsUtils.createGuid(), 1, modelId, dsUtils.aid(), config, config2.toString(), UInteger.valueOf(user.getId()));
                    }
                }
            }
            else
            {
                itemDAO.createItem(itemID, 1, modelId, dsUtils.aid(), config, config2.toString(),UInteger.valueOf(user.getId()));
            }
            ds.updateBalances(false);
            return new EntryPurchaseResult(baseItemID,  (int) quantity);
        }
        return new ServiceResult(false);
    }

    private void goldCurr(UserDaoImpl updateUser, Double quantity, item_entries itemEntries, User user) {
        if (Integer.parseInt(itemEntries.getSalePriceGold()) <= 0)
        {
            Number price = 10;
            updateUser.updateUserGold(user.getId(), BigDecimal.valueOf(Long.parseLong(String.valueOf(price))));
        }
        else
        {
            double price = Double.parseDouble(itemEntries.getSalePriceGold()) * Double.parseDouble(String.valueOf(quantity));
            updateUser.updateUserGold(user.getId(), BigDecimal.valueOf(Double.parseDouble(String.valueOf(price))));
        }
    }
}
