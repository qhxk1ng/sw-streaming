package com.smallworlds.swds;

import com.smallworlds.daoimpl.ItemsDaoImpl;
import com.smallworlds.entity.model.search.external.amf.result.ItemAvailabilityResult;
import com.smallworlds.service.result.ListResult;

public class model {
    public Object getSearchableItems(Object[] params) {
//        ArrayList<Model> models = new ArrayList<>(ItemsDaoImpl.getSearchableItems());
        return new ListResult(ItemsDaoImpl.getSearchableItems());

    }
    public Object getAvailabilityInfo(Object[] params) {
        // params[0] is a string array of modelIds
        String[] modelIds = String.valueOf(params[0]).split(",");
        // remove any [ and ] characters
        for (int i = 0; i < modelIds.length; i++) {
            modelIds[i] = modelIds[i].replaceAll("\\[", "").replaceAll("\\]", "");
            // remove any leading or trailing whitespace
            modelIds[i] = modelIds[i].trim();
        }

        return new ItemAvailabilityResult(
                ItemsDaoImpl.getAvailabilityInfo(
                        modelIds
                ),
                null
        );
    }
}
