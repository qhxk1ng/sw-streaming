package com.smallworlds.entity.avatar.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

public class ChoosenAvatarResult extends ServiceResult
{
    public String thumbPostfix;
    public String avatarPremiumOptions;
    public String snapshotPostfix;
    public String avatarId;
    public String avatarNameInstance;
    public String avatarFName;
    public String avatarLName;
    public Number avatarUniqueSpaceVisits = 0;
    public Object[] artifacts;
    public String avatarName; //full name lowercase
    public String homeSpaceId;
    public Integer timeInSpaces;
    public String config;
    public Object[] missionKeys;
    public String headPostfix;

    public ChoosenAvatarResult()
    {
        super();

    }

    public ChoosenAvatarResult(String avatarId, String avatarName, String avatarNameInstance, String avatarFName, String avatarLName, String avatarPremiumOptions, String headPostfix, String snapshotPostfix, String thumbPostfix, String homeSpaceId, Integer timeInSpaces, String config, Object[] missionKeys, Object[] artifacts)
    {
        super();
        this.avatarId = avatarId;
        this.avatarName = avatarName;
        this.avatarNameInstance = avatarNameInstance;
        this.avatarFName = avatarFName;
        this.avatarLName = avatarLName;
        this.avatarPremiumOptions = avatarPremiumOptions;
        this.headPostfix = headPostfix;
        this.snapshotPostfix = snapshotPostfix;
        this.thumbPostfix = thumbPostfix;
        this.homeSpaceId = homeSpaceId;
        this.timeInSpaces = timeInSpaces;
        this.config = config;
        this.missionKeys = missionKeys;
        this.artifacts = artifacts;
    }

}
