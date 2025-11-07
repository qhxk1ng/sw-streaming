package com.smallworlds.widget.farm.plant.core.external.result;

import com.smallworlds.service.result.ServiceResult;

import java.util.Date;

public class InitializePanelResult extends ServiceResult {
    public Date serverDate;
    public long tokensBalance;
    public long goldBalance;

    public InitializePanelResult(Date serverDate, long tokensBalance, long goldBalance) {
        this.serverDate = serverDate;
        this.tokensBalance = tokensBalance;
        this.goldBalance = goldBalance;
    }
}
