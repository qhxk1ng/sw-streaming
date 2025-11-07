package com.smallworlds.service.result;

import java.util.ArrayList;

public class TypedRecordSetResult extends RecordSetResult {
    public TypedRecordSetResult() {
       super();
    }

//    public TypedRecordSetResult(ObjectMap<Object, Object> recordSet) {
//        super(recordSet);
//    }
    public TypedRecordSetResult(ArrayList<Object> recordSet) {
        super(recordSet);
    }


}
