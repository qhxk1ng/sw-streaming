package com.smallworlds.service.entity.avatar;

import com.smallworlds.service.result.DataResult;
import org.red5.server.adapter.ApplicationAdapter;

public class stats extends ApplicationAdapter
{

    public DataResult getOnlineAvatarsCount()
    {
        return  new DataResult(0);
    }
}
