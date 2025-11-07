package com.smallworlds.entity.catalog.entry.external.amf.result;

import java.util.ArrayList;
import java.util.Date;

public class ActiveEntryResult {
    public String icon;
    public String desc;
    public Number allowedCount;
    public String childEntryNames;
    public Number originalPriceGold;
    public Number orderIndex;
    public Date expiryDate;
    public String modelTags;
    public String modelClassId;
    public boolean isSingleItemEntry;
    public Number originalPriceTokens;
    public boolean isSingleCPEntry;
    public Number shareDiscount;
    public Number priceTokens;
    public ArrayList<Object> childEntries = new ArrayList<>();
    public boolean isBundleEntry;
    public String id;
    public String modelSource;
    public String name;
    public Number priceGold;
    public Number quantity;
    public boolean vipOnly;
    public Number totalTime;
    public Number timeRemaining;

    public ActiveEntryResult() {
        this.icon = "";
        this.desc = "";
        this.allowedCount = 0;
        this.childEntryNames = "";
        this.originalPriceGold = 0;
        this.orderIndex = 0;
        this.expiryDate = new Date();
        this.modelTags = "";
        this.modelClassId = "";
        this.isSingleItemEntry = false;
        this.originalPriceTokens = 0;
        this.isSingleCPEntry = false;
        this.shareDiscount = 0;
        this.priceTokens = 0;
        this.isBundleEntry = false;
        this.id = "";
        this.modelSource = "";
        this.name = "";
        this.priceGold = 0;
        this.quantity = 0;
        this.vipOnly = false;
        this.totalTime = 0;
        this.timeRemaining = 0;
    }

    public ActiveEntryResult(String icon, String desc, Number allowedCount, String childEntryNames, Number originalPriceGold, Number orderIndex, Date expiryDate, String modelTags, String modelClassId, boolean isSingleItemEntry, Number originalPriceTokens, boolean isSingleCPEntry, Number shareDiscount, Number priceTokens, ArrayList<Object> childEntries, boolean isBundleEntry, String id, String modelSource, String name, Number priceGold, Number quantity, boolean vipOnly, Number totalTime, Number timeRemaining) {
        this.icon = icon;
        this.desc = desc;
        this.allowedCount = allowedCount;
        this.childEntryNames = childEntryNames;
        this.originalPriceGold = originalPriceGold;
        this.orderIndex = orderIndex;
        this.expiryDate = expiryDate;
        this.modelTags = modelTags;
        this.modelClassId = modelClassId;
        this.isSingleItemEntry = isSingleItemEntry;
        this.originalPriceTokens = originalPriceTokens;
        this.isSingleCPEntry = isSingleCPEntry;
        this.shareDiscount = shareDiscount;
        this.priceTokens = priceTokens;
        this.childEntries = childEntries;
        this.isBundleEntry = isBundleEntry;
        this.id = id;
        this.modelSource = modelSource;
        this.name = name;
        this.priceGold = priceGold;
        this.quantity = quantity;
        this.vipOnly = vipOnly;
        this.totalTime = totalTime;
        this.timeRemaining = timeRemaining;
    }

}
