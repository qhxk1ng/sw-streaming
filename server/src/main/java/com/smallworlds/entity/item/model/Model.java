package com.smallworlds.entity.item.model;

public class Model {
    public String tags;
    public String icon;
    public String desc;
    public Number allowedCount;
    public String editControl;
    public String gameId;
    public String accessControl;
    public boolean premiumOnly;
    public String xml;
    public String type;
    public Number priceTokens;
    public String cid;
    public String id;
    public String category;
    public String source;
    public String details;
    public String xpLevelScriptId;
    public String xpLevelTypeId;
    public Number priceGold;
    public String moveControl;
    public Number minXPLevel;
    public boolean destroyOnly;
    public boolean voucher;
    public Number price;
    public boolean defaultEmote;
    public boolean stackable;
    public boolean NPC;

    public Model() {
        super();
    }

    public Model(String tags, String icon, String desc, Number allowedCount, String editControl, String gameId, String accessControl, boolean premiumOnly, String xml, String type, Number priceTokens, String cid, String id, String category, String source, String details, String xpLevelScriptId, String xpLevelTypeId, Number priceGold, String moveControl, Number minXPLevel, boolean destroyOnly, boolean voucher, Number price, boolean defaultEmote, boolean stackable, boolean NPC) {
        super();
        this.tags = tags;
        this.icon = icon;
        this.desc = desc;
        this.allowedCount = allowedCount;
        this.editControl = editControl;
        this.gameId = gameId;
        this.accessControl = accessControl;
        this.premiumOnly = premiumOnly;
        this.xml = xml;
        this.type = type;
        this.priceTokens = priceTokens;
        this.cid = cid;
        this.id = id;
        this.category = category;
        this.source = source;
        this.details = details;
        this.xpLevelScriptId = xpLevelScriptId;
        this.xpLevelTypeId = xpLevelTypeId;
        this.priceGold = priceGold;
        this.moveControl = moveControl;
        this.minXPLevel = minXPLevel;
        this.destroyOnly = destroyOnly;
        this.voucher = voucher;
        this.price = price;
        this.defaultEmote = defaultEmote;
        this.stackable = stackable;
        this.NPC = NPC;
    }

}
