package com.smallworlds.catalog.entry.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

public class EntryPurchaseResult extends ServiceResult
{
    public String baseItemId;
    public Number purchasedQuantity;

    public EntryPurchaseResult() {
        super();
    }

    public EntryPurchaseResult(final String baseItemId, final Number purchasedQuantity) {
        super();
        this.baseItemId = baseItemId;
        this.purchasedQuantity = purchasedQuantity;
    }

}
