package com.smallworlds.entity.space.core.dao.data;

public class Space {
    public Number lastPurchasedTokens;
    public boolean isShowroom;
    public String desc;
    public String avatarId;
    public boolean indexed;
    public String ownerId;
    public boolean allowEmbedURLs;
    public String joinChannelId;
    public Number votes;
    public String accessControl;
    public String type;
    public boolean showAds;
    public Number instanceKey;
    public String id;
    public boolean lastPurchasedWithTokens;
    public Number lastPurchasedGold;
    public String details;
    public Number maxInstances;
    public String acccessPassword;
    public boolean dirty;
    public Number bayesianRating;
    public String config;
    public String worldId = "1";
    public boolean joinChannel;
    public Number salePriceTokens;
    public boolean instanceable;
    public boolean showInSearch;
    public String thumbnailSource;
    public Number salePriceGold;
    public String modelId;
    public String snapshotSource;
    public String forSale;
    public String iconSource;
    public Number featuredIndex;
    public Number maxVisitors;
    public boolean active;
    public Number rating;
    public boolean modelSale;
    public boolean instanceSale;

    public Space() {
    }

    public Space(Number lastPurchasedTokens, boolean isShowroom, String desc, String avatarId, boolean indexed, String ownerId, boolean allowEmbedURLs, String joinChannelId, Number votes, String accessControl, String type, boolean showAds, Number instanceKey, String id, boolean lastPurchasedWithTokens, Number lastPurchasedGold, String details, Number maxInstances, String acccessPassword, boolean dirty, Number bayesianRating, String config, String worldId, boolean joinChannel, Number salePriceTokens, boolean instanceable, boolean showInSearch, String thumbnailSource, Number salePriceGold, String modelId, String snapshotSource, String forSale, String iconSource, Number featuredIndex, Number maxVisitors, boolean active, Number rating, boolean modelSale, boolean instanceSale) {
        this.lastPurchasedTokens = lastPurchasedTokens;
        this.isShowroom = isShowroom;
        this.desc = desc;
        this.avatarId = avatarId;
        this.indexed = indexed;
        this.ownerId = ownerId;
        this.allowEmbedURLs = allowEmbedURLs;
        this.joinChannelId = joinChannelId;
        this.votes = votes;
        this.accessControl = accessControl;
        this.type = type;
        this.showAds = showAds;
        this.instanceKey = instanceKey;
        this.id = id;
        this.lastPurchasedWithTokens = lastPurchasedWithTokens;
        this.lastPurchasedGold = lastPurchasedGold;
        this.details = details;
        this.maxInstances = maxInstances;
        this.acccessPassword = acccessPassword;
        this.dirty = dirty;
        this.bayesianRating = bayesianRating;
        this.config = config;
        this.worldId = worldId;
        this.joinChannel = joinChannel;
        this.salePriceTokens = salePriceTokens;
        this.instanceable = instanceable;
        this.showInSearch = showInSearch;
        this.thumbnailSource = thumbnailSource;
        this.salePriceGold = salePriceGold;
        this.modelId = modelId;
        this.snapshotSource = snapshotSource;
        this.forSale = forSale;
        this.iconSource = iconSource;
        this.featuredIndex = featuredIndex;
        this.maxVisitors = maxVisitors;
        this.active = active;
        this.rating = rating;
        this.modelSale = modelSale;
        this.instanceSale = instanceSale;
    }



}
