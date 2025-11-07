package com.smallworlds.service.result;

import java.util.ArrayList;

public class UntypedRecordSetResult extends ServiceResult
{
    public Number startIndex;
    public Number maxLength;
    public Number totalCount;
    public ArrayList<Object>  recordSet;
    public UntypedRecordSetResult()
    {
        super();
        this.startIndex = 0;
        this.maxLength = 0;
        this.totalCount = 0;
        this.recordSet = new ArrayList<>();
    }

    public UntypedRecordSetResult(ArrayList<Object> recordSet)
    {
        super();
        this.startIndex = 0;
        this.maxLength = 0;
        this.totalCount = 0;
        this.recordSet = recordSet;
    }
}
