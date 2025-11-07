package com.smallworlds.service.user.result;

import com.smallworlds.service.result.ServiceResult;
import org.red5.io.utils.ObjectMap;

public class UserCPSettingsResult extends ServiceResult
{
    public ObjectMap<Object, Object> data;
    public UserCPSettingsResult(ObjectMap<Object, Object> data)
    {
        super();
        for (Object key : data.keySet())
        {
            assert false;
            this.data.put(key, data.get(key));
        }
    }
}
