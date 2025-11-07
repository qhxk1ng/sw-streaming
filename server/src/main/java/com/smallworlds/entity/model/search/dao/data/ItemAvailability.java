package com.smallworlds.entity.model.search.dao.data;

import com.smallworlds.entity.catalog.entry.external.amf.result.ActiveEntryResult;

public class ItemAvailability {
    public String modelId;
    public Number originalTokens;
    public Number originalGold;
    public Number saleDiscount;
    public ActiveEntryResult catalogEntry;
    public Number tokens;
    public Number quantity;
    public Number gold;
    public String type;
    public String id;

    public ItemAvailability() {
        this.modelId = "";
        this.originalTokens = 0;
        this.originalGold = 0;
        this.saleDiscount = 0;
        this.catalogEntry = new ActiveEntryResult();
        this.tokens = 0;
        this.quantity = 0;
        this.gold = 0;
        this.type = "";
        this.id = "";
    }

    public ItemAvailability(String modelId, Number originalTokens, Number originalGold, Number saleDiscount, ActiveEntryResult catalogEntry, Number tokens, Number quantity, Number gold, String type, String id) {
        this.modelId = modelId;
        this.originalTokens = originalTokens;
        this.originalGold = originalGold;
        this.saleDiscount = saleDiscount;
        this.catalogEntry = catalogEntry;
        this.tokens = tokens;
        this.quantity = quantity;
        this.gold = gold;
        this.type = type;
        this.id = id;
    }



}
