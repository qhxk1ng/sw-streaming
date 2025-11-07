package com.smallworlds.swds;

import com.smallworlds.service.result.DataResult;
import com.smallworlds.service.result.TypedRecordSetResult;
import com.smallworlds.store.subscription.external.amf.data.SubscriptionStatus;

public class subscription {
    public Object getPurchasedBundlesForUser(Object[] params) {
        return new TypedRecordSetResult();
    }
    public Object getMySubscriptionStatus(Object[] params) {return new DataResult(new SubscriptionStatus(
            "1", // id
            // june 23 2021 17:18:35
            new java.util.Date(1624475915000L), // vipSince
            new java.util.Date(1624475915000L), // startDate
            false, // isRecurring
            null, // recurringDate
            7, // status
            //in 50 years
            new java.util.Date(System.currentTimeMillis() + 50L * 365L * 24L * 60L * 60L * 1000L) // endDate



    ));}
}
