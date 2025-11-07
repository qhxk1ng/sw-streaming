package com.smallworlds.entity.space.result;

import com.smallworlds.service.result.ServiceResult;

import java.util.Date;

public class ClientIdResult {
    public Date serverTime;
    public ServiceResult success;
    public String clientId;

    public ClientIdResult(String clientId, Date serverTime) {
        super();
        this.serverTime = serverTime;
        this.success = new ServiceResult();
        this.clientId = clientId;
    }
}
