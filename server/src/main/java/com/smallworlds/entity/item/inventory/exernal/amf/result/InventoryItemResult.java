package com.smallworlds.entity.item.inventory.exernal.amf.result;

import com.smallworlds.service.result.ServiceResult;

public class InventoryItemResult extends ServiceResult {
    public Number count;
    public Number modelPriceTokens;
    public String modelClassId;
    public String modelTags;
    public String giftedByAvatarLastName;
    public Number modelAllowedCount;
    public String iconPostfix;
    public boolean lastPurchasedWithTokens;
    public String modelSource;
    public String modelDetails;
    public String modelDesc;
    public String config;
    public String giftedByAvatarId;
    public boolean hasPersistedConfig;
    public String giftWrapModelSource;
    public Number modelMinXPLevel;
    public Number modelPriceGold;
    public String itemId;
    public String giftedByAvatarFirstName;
    public Number valueTokens;
    public String modelId;
    public Number valueGold;
    public String modelIcon;
    public String giftedByAvatarThumbPostfix;

    public InventoryItemResult() {
        super();
    }
    public InventoryItemResult(Number count, Number modelPriceTokens, String modelClassId, String modelTags, String giftedByAvatarLastName, Number modelAllowedCount, String iconPostfix, boolean lastPurchasedWithTokens, String modelSource, String modelDetails, String modelDesc, String config, String giftedByAvatarId, boolean hasPersistedConfig, String giftWrapModelSource, Number modelMinXPLevel, Number modelPriceGold, String itemId, String giftedByAvatarFirstName, Number valueTokens, String modelId, Number valueGold, String modelIcon, String giftedByAvatarThumbPostfix) {
        super();
        this.count = count;
        this.modelPriceTokens = modelPriceTokens;
        this.modelClassId = modelClassId;
        this.modelTags = modelTags;
        this.giftedByAvatarLastName = giftedByAvatarLastName;
        this.modelAllowedCount = modelAllowedCount;
        this.iconPostfix = iconPostfix;
        this.lastPurchasedWithTokens = lastPurchasedWithTokens;
        this.modelSource = modelSource;
        this.modelDetails = modelDetails;
        this.modelDesc = modelDesc;
        this.config = config;
        this.giftedByAvatarId = giftedByAvatarId;
        this.hasPersistedConfig = hasPersistedConfig;
        this.giftWrapModelSource = giftWrapModelSource;
        this.modelMinXPLevel = modelMinXPLevel;
        this.modelPriceGold = modelPriceGold;
        this.itemId = itemId;
        this.giftedByAvatarFirstName = giftedByAvatarFirstName;
        this.valueTokens = valueTokens;
        this.modelId = modelId;
        this.valueGold = valueGold;
        this.modelIcon = modelIcon;
        this.giftedByAvatarThumbPostfix = giftedByAvatarThumbPostfix;
    }

}
