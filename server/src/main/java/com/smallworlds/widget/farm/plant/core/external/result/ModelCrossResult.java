package com.smallworlds.widget.farm.plant.core.external.result;

import com.smallworlds.service.result.ServiceResult;
import org.red5.io.utils.ObjectMap;

import java.util.ArrayList;

public class ModelCrossResult extends ServiceResult {
    //data.modelCross.odds

    public ArrayList<Object> modelCross = new ArrayList<Object>();
    ObjectMap<String,Object> crossData = new ObjectMap<String, Object>();

    public ModelCrossResult(ArrayList<Object> modelCross) {
        super();
        this.modelCross = modelCross;
    }

    public ModelCrossResult(ObjectMap<String, Object> crossData) {
        super();
        this.crossData = crossData;
    }



    public ModelCrossResult() {
        super();
        crossData.put("odds", "0.0");
        crossData.put("minXPLevel", 0);
        crossData.put("successXP", 0);
        modelCross.add(crossData);

    }


}
