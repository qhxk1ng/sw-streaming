package com.smallworlds.entity.space.result;

import com.smallworlds.service.result.ServiceResult;

public class LockResult extends ServiceResult {
    public String holderId;
    public String name;
    public boolean acquired;

}
