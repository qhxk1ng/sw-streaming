package com.smallworlds.service.entity;

import com.smallworlds.service.result.RecordSetResult;

import java.util.ArrayList;

public class ModelService
{
    private ArrayList<Object> params = new ArrayList<>();

    public RecordSetResult getAllModels()
    {
        return new RecordSetResult(params);
    }
    public RecordSetResult getItemModels()
    {
        return new RecordSetResult(params);
    }
    public RecordSetResult getSpaceModels()
    {
        return new RecordSetResult(params);
    }
}
