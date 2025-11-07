package com.smallworlds.entity.avatar.xp.core.dao.data;

public class AvatarXP {
    public String id;
    public Number level;
    public String avatarId;
    public Number xp;
    public String xpType;
    public Number highestLevel;

    public AvatarXP() {
        super();
    }

    public AvatarXP(String id, Number level, String avatarId, Number xp, String xpType, Number highestLevel) {
        this.id = id;
        this.level = level;
        this.avatarId = avatarId;
        this.xp = xp;
        this.xpType = xpType;
        this.highestLevel = highestLevel;
    }

}
