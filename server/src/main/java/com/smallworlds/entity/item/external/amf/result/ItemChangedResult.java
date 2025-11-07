package com.smallworlds.entity.item.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

public class ItemChangedResult extends ServiceResult {
    public String item_id;
    public String model_source;

    public ItemChangedResult(String itemId, String modelSource) {
        super();
        this.item_id = itemId;
        this.model_source = modelSource;
    }
}
