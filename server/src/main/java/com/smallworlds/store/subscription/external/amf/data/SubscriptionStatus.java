package com.smallworlds.store.subscription.external.amf.data;

import com.smallworlds.service.result.ServiceResult;

import java.util.Date;

public class SubscriptionStatus  {

    public String id;
    public Date vipSince;
    public Date startDate;
    public boolean isRecurring;
    public Date recurringDate;
    public Number status;
    public Date endDate;

public SubscriptionStatus() {
        super();
    }

    public SubscriptionStatus(String id, Date vipSince, Date startDate, boolean isRecurring, Date recurringDate, Number status, Date endDate) {
        super();
        this.id = id;
        this.vipSince = vipSince;
        this.startDate = startDate;
        this.isRecurring = isRecurring;
        this.recurringDate = recurringDate;
        this.status = status;
        this.endDate = endDate;
    }

}
