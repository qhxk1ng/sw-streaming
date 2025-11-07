package com.smallworlds.service.result;

import org.red5.io.utils.ObjectMap;

import java.util.ArrayList;

public class RecordSetResult extends ServiceResult {
//    private ObjectMap<Object, Object> recordSet = new ObjectMap<>();
    public ArrayList<Object> recordSet = new ArrayList<>();
    private ObjectMap<Object, Object> metadata = new ObjectMap<>();
    public Number totalCount = 0;
    public Number maxLength = 0;
    public Number startIndex = 0;

    public RecordSetResult()
    {
        super();
    }


    public RecordSetResult(ArrayList<Object> avatars) {
        super(true);
        this.recordSet = avatars;
        this.totalCount = recordSet.size();
this.success = true;    }

    public RecordSetResult(ObjectMap<Object, Object> recordSet)
    {
        super();
        ArrayList<Object> recordSetArray = new ArrayList<>();
        for (Object key : recordSet.keySet())
        {
            recordSetArray.add(recordSet.get(key));
        }
        this.recordSet = recordSetArray;
        // count how many entries are in the recordSet
        this.totalCount = recordSetArray.size();

    }



}
