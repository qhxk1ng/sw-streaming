package com.smallworlds.entity.model.search.external.amf.result;

import com.smallworlds.entity.model.search.dao.data.ItemAvailability;
import com.smallworlds.service.result.ServiceResult;

import java.util.ArrayList;

public class ItemAvailabilityResult extends ServiceResult {
    public ArrayList<ItemAvailability> modelAvailability;
    public ArrayList<Object> catalogBundleAvailability;

    public ItemAvailabilityResult() {
        this.modelAvailability = new ArrayList<>();
        this.catalogBundleAvailability = new ArrayList<>();
    }

public ItemAvailabilityResult(ArrayList<ItemAvailability> modelAvailability, ArrayList<Object> catalogBundleAvailability) {
        this.modelAvailability = modelAvailability;
        this.catalogBundleAvailability = catalogBundleAvailability;
    }
}
