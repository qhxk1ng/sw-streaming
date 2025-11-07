package com.smallworlds.entity.item.external.amf.result;

import com.smallworlds.entity.item.model.Model;
import com.smallworlds.service.result.ServiceResult;

import java.util.ArrayList;

public class ModelListResult extends ServiceResult {
    //itemGetModels
    public ArrayList<Model> models;

    public ModelListResult() {
        super();
        this.models = new ArrayList<>();
    }

public ModelListResult(ArrayList<Model> models) {
        super();
        this.models = models;
    }

}
