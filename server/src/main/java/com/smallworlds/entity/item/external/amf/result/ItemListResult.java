package com.smallworlds.entity.item.external.amf.result;

import com.smallworlds.entity.item.detail.service.data.ItemDetails;
import com.smallworlds.service.result.ServiceResult;

import java.util.ArrayList;

public class ItemListResult extends ServiceResult {
    public ArrayList<ItemDetails> items;

    public ItemListResult() {
        super();
        this.items = new ArrayList<>();
    }

    public ItemListResult(ArrayList<ItemDetails> items) {
        super();
        this.items = items;
    }

}
