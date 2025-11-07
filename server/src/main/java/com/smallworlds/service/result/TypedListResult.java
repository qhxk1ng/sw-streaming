package com.smallworlds.service.result;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TypedListResult extends ListResult {
    public TypedListResult()
    {
        super();
    }
    public TypedListResult(ArrayList list)
    {
        super((List<Map<String, Object>>) list);
    }

}
