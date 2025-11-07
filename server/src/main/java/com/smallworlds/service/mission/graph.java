package com.smallworlds.service.mission;

import com.smallworlds.service.result.RecordSetResult;

import java.util.ArrayList;

public class graph
{
    public RecordSetResult getAllMissionNodes()
    {
        ArrayList<Object> params = new ArrayList<Object>();
        return new RecordSetResult(params);
    }
}
