package com.smallworlds.entity.model.search.external.amf.result;

import com.smallworlds.entity.item.model.Model;
import com.smallworlds.service.result.ListResult;

import java.util.ArrayList;

public class SearchableModelResult extends ListResult {
    public ArrayList<Model> model;



    public SearchableModelResult() {
        this.model = new ArrayList<Model>();
    }

    public SearchableModelResult(ArrayList<Model> model) {
        super();
        this.model = model;
    }

}
