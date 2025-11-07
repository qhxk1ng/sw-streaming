package com.smallworlds.service.user;

import com.smallworlds.service.result.RecordSetResult;

import java.util.ArrayList;

public class groups
{
    public RecordSetResult getUserGroups()
    {
        ArrayList<Object> params = new ArrayList<Object>();
        return new RecordSetResult(params);
    }
}
