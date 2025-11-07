package com.smallworlds.service;

import com.smallworlds.service.result.RecordSetResult;

import java.util.ArrayList;

public class conditionrule
{
    public RecordSetResult getAllActiveConditionRules()
    {
        ArrayList<Object> params = new ArrayList<Object>();
        return new RecordSetResult(params);
    }
}
