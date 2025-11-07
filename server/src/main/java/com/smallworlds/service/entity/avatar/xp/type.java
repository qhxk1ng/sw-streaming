package com.smallworlds.service.entity.avatar.xp;

import com.smallworlds.service.result.RecordSetResult;

import java.util.ArrayList;

public class type
{
    public RecordSetResult getAllXPTypes()
    {
        ArrayList<Object> params = new ArrayList<Object>();
        return new RecordSetResult(params);
    }
}
