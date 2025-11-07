package com.smallworlds.service.catalog;

import com.smallworlds.service.result.RecordSetResult;

import java.util.ArrayList;

public class category
{
    // Item Categories ? I forgot
    public RecordSetResult getAllCategories()
    {
        ArrayList<Object> params = new ArrayList<Object>();
        return new RecordSetResult(params);
    }
}
