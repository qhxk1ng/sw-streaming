package com.smallworlds.swds;

import com.smallworlds.daoimpl.AvatarsDaoImpl;
import com.smallworlds.daoimpl.ItemsDaoImpl;
import com.smallworlds.daoimpl.UserDaoImpl;
import com.smallworlds.entities.Items;
import com.smallworlds.entities.avatar.Avatars;
import com.smallworlds.entity.item.external.amf.result.ItemListResult;
import com.smallworlds.entity.item.external.amf.result.ModelListResult;
import com.smallworlds.service.result.ErrorResult;
import com.smallworlds.service.result.ListResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.TypedRecordSetResult;
import com.smallworlds.util.dsUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;

public class item {

    public Object getMyInventory(Object[] params)
    {
        if (dsUtils.invalidSession()) return new ServiceResult(false);
        String aid = dsUtils.aid();
        Avatars avatar = AvatarsDaoImpl.getAvatarById(aid);
        assert avatar != null;
        ArrayList<Object> inventory = AvatarsDaoImpl.getInventory(new Object[]{"", avatar, ""});
        return new TypedRecordSetResult(inventory);
    }
    public Object getMyEmotes(Object[] params)
    {
        if (dsUtils.invalidSession()) return new ServiceResult(false);
        String aid = dsUtils.aid();
        Avatars avatar = AvatarsDaoImpl.getAvatarById(aid);
        assert avatar != null;
        ArrayList<Object> emotes = AvatarsDaoImpl.getInventory(new Object[]{"emotes", avatar, ""});
        assert emotes != null;
        return new ListResult(emotes);
    }
    public Object getMySpeechBubbles(Object[] params)
    {
        if (dsUtils.invalidSession()) return new ServiceResult(false);
        String aid = dsUtils.aid();
        Avatars avatar = AvatarsDaoImpl.getAvatarById(aid);
        assert avatar != null;
        ArrayList<Object> bubbles = AvatarsDaoImpl.getInventory(new Object[]{"bubbles", avatar, ""});
        assert bubbles != null;
        return new ListResult(bubbles);
    }

    public Object getMyItems(Object[] params)
    {
        String type = (String) params[1];
        if (dsUtils.invalidSession()) return new ServiceResult(false);
        String aid = dsUtils.aid();
        Avatars avatar = AvatarsDaoImpl.getAvatarById(aid);
        assert avatar != null;
        return new ItemListResult(Objects.requireNonNull(AvatarsDaoImpl.getIemDetails(new Object[]{type, avatar, ""})));
    }

    public Object getModels(Object[] params)
    {
        String tag = (String) params[1];
        if (dsUtils.invalidSession()) return new ErrorResult(2);
        return new ModelListResult(ItemsDaoImpl.getModels(tag));
    }
    public Object refundItem(Object[] params)
    {


        if (dsUtils.invalidSession()) return new ServiceResult(false);
        if(params.length == 3)
        {
            dsUtils ds = new dsUtils();
            UserDaoImpl updateUser = new UserDaoImpl();
            String itemID = (String) params[1];
            double quantity = Double.parseDouble(String.valueOf(params[2]));
            ItemsDaoImpl itemDao = new ItemsDaoImpl();
            Items item = itemDao.getModelFromId(itemID);
            if (item.getModel_price_tokens() == null || item.getModel_price_gold().intValue() > item.getModel_price_tokens().intValue() ) // refund gold
                updateUser.addUserGold(dsUtils.getUser().getId(), new BigDecimal(item.getModel_price_gold().intValue() /2 * (int)quantity));
            else   // refund tokens
                updateUser.addUserTokens(dsUtils.getUser().getId(), new BigDecimal(item.getModel_price_tokens() /2 * (int)quantity));

            itemDao.destroyItem(itemID);
            ds.updateBalances(false);
            return new ServiceResult(true);
        }

        return new ServiceResult(false);
    }

    public Object destroyItem(Object[] params)
    {
        if (dsUtils.invalidSession()) return new ServiceResult(false);
        if(params.length == 3)
        {
            String itemID = (String) params[1];
            ItemsDaoImpl itemDao = new ItemsDaoImpl();
            itemDao.destroyItem(itemID);
            return new ServiceResult(true);
        }
        return new ServiceResult(false);
    }
}
