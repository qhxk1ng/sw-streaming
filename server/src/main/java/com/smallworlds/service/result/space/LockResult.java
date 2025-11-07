package com.smallworlds.service.result.space;

import com.smallworlds.service.result.ServiceResult;
import org.red5.io.utils.ObjectMap;

public class LockResult extends ServiceResult
{
    public LockResult(ObjectMap<Object, Object> data)
    {
        super();
        data.replaceAll((k, v) -> v);
    }
}
