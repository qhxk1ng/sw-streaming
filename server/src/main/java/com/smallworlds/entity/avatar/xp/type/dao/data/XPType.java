package com.smallworlds.entity.avatar.xp.type.dao.data;

public class XPType {
    public String id;
    public String desc;
    public Number dailyCap;
    public Number levelCap;
    public String clientScriptUrl;

    public XPType() {
        super();
    }
    public XPType(String id, String desc, Number dailyCap, Number levelCap, String clientScriptUrl) {
        super();
        this.id = id;
        this.desc = desc;
        this.dailyCap = dailyCap;
        this.levelCap = levelCap;
        this.clientScriptUrl = clientScriptUrl;
    }
}
