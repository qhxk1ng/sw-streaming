package com.smallworlds.service.result;

import org.red5.io.utils.ObjectMap;

public class RecordResult extends ServiceResult
{
    private ObjectMap<Object,Object> record;

    public RecordResult(ObjectMap<Object,Object> record)
    {
        this.record = record;
    }

    public ObjectMap<Object,Object> getRecord()
    {
        return record;
    }

    public void setRecord(ObjectMap<Object,Object> record)
    {
        this.record = record;
    }
}
