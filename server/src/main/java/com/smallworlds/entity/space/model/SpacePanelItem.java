package com.smallworlds.entity.space.model;

import com.smallworlds.entity.space.core.dao.data.Space;

public class SpacePanelItem {
    public Number lastPurchasedTokens;
    public String avatarDetails;
    public String desc;
    public String avatarId;
    public Number modelPriceTokens;
    public String spaceRoleAccess;
    public Number votes;
    public String accessControl;
    public String avatarFName;
    public String avatarLName;
    public String type;
    public String id;
    public String details;
    public Number lastPurchasedAmount;
    public Number salePriceTokens;
    public boolean fav;
    public Number currentVisitors;
    public String thumbnailSource;
    public String modelId;
    public String snapshotSource;
    public String forSale;
    public String iconSource;
    public String spaceOwner;
    public Number modelPrice;
    public Number salePrice;
    public Number rating;
    public Space spaceDetails;

    public SpacePanelItem() {
    }

    public SpacePanelItem(Number lastPurchasedTokens, String avatarDetails, String desc, String avatarId, Number modelPriceTokens, String spaceRoleAccess, Number votes, String accessControl, String avatarFName, String avatarLName, String type, String id, String details, Number lastPurchasedAmount, Number salePriceTokens, boolean fav, Number currentVisitors, String thumbnailSource, String modelId, String snapshotSource, String forSale, String iconSource, String spaceOwner, Number modelPrice, Number salePrice, Number rating, Space spaceDetails) {
        this.lastPurchasedTokens = lastPurchasedTokens;
        this.avatarDetails = avatarDetails;
        this.desc = desc;
        this.avatarId = avatarId;
        this.modelPriceTokens = modelPriceTokens;
        this.spaceRoleAccess = spaceRoleAccess;
        this.votes = votes;
        this.accessControl = accessControl;
        this.avatarFName = avatarFName;
        this.avatarLName = avatarLName;
        this.type = type;
        this.id = id;
        this.details = details;
        this.lastPurchasedAmount = lastPurchasedAmount;
        this.salePriceTokens = salePriceTokens;
        this.fav = fav;
        this.currentVisitors = currentVisitors;
        this.thumbnailSource = thumbnailSource;
        this.modelId = modelId;
        this.snapshotSource = snapshotSource;
        this.forSale = forSale;
        this.iconSource = iconSource;
        this.spaceOwner = spaceOwner;
        this.modelPrice = modelPrice;
        this.salePrice = salePrice;
        this.rating = rating;
        this.spaceDetails = spaceDetails;
    }

}
