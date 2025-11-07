package com.smallworlds.widget.farm.plant.core.external.result;

import com.smallworlds.service.result.ServiceResult;

public class PlanterResult extends ServiceResult {
    public String config;

    public PlanterResult() {
        super();
    }

    public PlanterResult(String config) {
        super();
        this.config = config;
    }
}
