package com.smallworlds.entity.item.core.dao.data;

public class Item {
public String spaceId;
public Number salePriceTokens;
public Number lastPurchasedAmount;
public Number lastPurchasedTokens;
public String config;
public String moveControl;
public Number count;
public Number salePrice;
public String giftedByAvatar;
public String accessControl;
public String id;
public byte purchasedWithTokens;
public String modelId;
public String giftOpenDate;
public String giftWrapModelId;
public String ownerId;
public String forSale;
public String editControl;
public boolean widgetPersistence;
public String iconPostfix;

public Item() {
    super();
    this.spaceId = "";
    this.salePriceTokens = 0;
    this.lastPurchasedAmount = 0;
    this.lastPurchasedTokens = 0;
    this.config = "";
    this.moveControl = "";
    this.count = 0;
    this.salePrice = 0;
    this.giftedByAvatar = "";
    this.accessControl = "";
    this.id = "";
    this.purchasedWithTokens = 0;
    this.modelId = "";
    this.giftOpenDate = "";
    this.giftWrapModelId = "";
    this.ownerId = "";
    this.forSale = "";
    this.editControl = "";
    this.widgetPersistence = false;
    this.iconPostfix = "";
}

public Item(String spaceId, Number salePriceTokens, Number lastPurchasedAmount, Number lastPurchasedTokens, String config, String moveControl, Number count, Number salePrice, String giftedByAvatar, String accessControl, String id, byte purchasedWithTokens, String modelId, String giftOpenDate, String giftWrapModelId, String ownerId, String forSale, String editControl, boolean widgetPersistence, String iconPostfix) {
    this.spaceId = spaceId;
    this.salePriceTokens = salePriceTokens;
    this.lastPurchasedAmount = lastPurchasedAmount;
    this.lastPurchasedTokens = lastPurchasedTokens;
    this.config = config;
    this.moveControl = moveControl;
    this.count = count;
    this.salePrice = salePrice;
    this.giftedByAvatar = giftedByAvatar;
    this.accessControl = accessControl;
    this.id = id;
    this.purchasedWithTokens = purchasedWithTokens;
    this.modelId = modelId;
    this.giftOpenDate = giftOpenDate;
    this.giftWrapModelId = giftWrapModelId;
    this.ownerId = ownerId;
    this.forSale = forSale;
    this.editControl = editControl;
    this.widgetPersistence = widgetPersistence;
    this.iconPostfix = iconPostfix;
}

}
