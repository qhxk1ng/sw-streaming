package com.smallworlds.entity.space.result;

import com.smallworlds.service.result.ServiceResult;

public class SpaceInfoResult extends ServiceResult {
    public Number lastPurchasedTokens;
    public String desc;
    public Object[] avatarDetails;
    public String avatarId;
    public String ownerId;
    public Number avatarNameInstance;
    public Object votes;
    public String accessControl;
    public String avatarFName;
    public String type;
    public String avatarLName;
    public String id;
    public String modelSource;
    public String details;
    public String spaceGroupId;
    public Boolean hasRated;
    public String config;
    public Number lastPurchasedAmount;
    public Boolean isFav;
    public String currentVisitors;
    public String spaceSnapashotSource;
    public Boolean isFirstTimeUser;
    public Boolean spaceJoinChannel;
    public Boolean isUserVip;
    public String spaceIconSource;
    public Boolean spaceShowAds;
    public String modelId;
    public String spaceThumbnailSource;
    public String rating;
    public Boolean spaceShowInSearch;
    public String spaceGroupName;


    public SpaceInfoResult() {
        super();
    }

    public SpaceInfoResult(Number lastPurchasedTokens, String desc, Object[] avatarDetails, String avatarId, String ownerId, Number avatarNameInstance, Object votes, String accessControl, String avatarFName, String type, String avatarLName, String id, String modelSource, String details, String spaceGroupId, Boolean hasRated, String config, Number lastPurchasedAmount, Boolean isFav, String currentVisitors, String spaceSnapashotSource, Boolean isFirstTimeUser, Boolean spaceJoinChannel, Boolean isUserVip, String spaceIconSource, Boolean spaceShowAds, String modelId, String spaceThumbnailSource, String rating, Boolean spaceShowInSearch, String spaceGroupName)
    {
        super();
        this.lastPurchasedTokens = lastPurchasedTokens;
        this.desc = desc;
        this.avatarDetails = avatarDetails;
        this.avatarId = avatarId;
        this.ownerId = ownerId;
        this.avatarNameInstance = avatarNameInstance;
        this.votes = votes;
        this.accessControl = accessControl;
        this.avatarFName = avatarFName;
        this.type = type;
        this.avatarLName = avatarLName;
        this.id = id;
        this.modelSource = modelSource;
        this.details = details;
        this.spaceGroupId = spaceGroupId;
        this.hasRated = hasRated;
        this.config = config;
        this.lastPurchasedAmount = lastPurchasedAmount;
        this.isFav = isFav;
        this.currentVisitors = currentVisitors;
        this.spaceSnapashotSource = spaceSnapashotSource;
        this.isFirstTimeUser = isFirstTimeUser;
        this.spaceJoinChannel = spaceJoinChannel;
        this.isUserVip = isUserVip;
        this.spaceIconSource = spaceIconSource;
        this.spaceShowAds = spaceShowAds;
        this.modelId = modelId;
        this.spaceThumbnailSource = spaceThumbnailSource;
        this.rating = rating;
        this.spaceShowInSearch = spaceShowInSearch;
        this.spaceGroupName = spaceGroupName;
    }
}
