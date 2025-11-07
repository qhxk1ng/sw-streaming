package com.smallworlds.content.interstitial.group.external.amf.result;

import com.smallworlds.content.interstitial.core.external.amf.result.InterstitialDetailsResult;
import com.smallworlds.service.result.ServiceResult;

import java.util.ArrayList;
import java.util.Date;

public class GroupDetailsResult extends ServiceResult {
    //TODO: implement this in DB, interstitial.getValidInterstitials > list
    private String id;
    private Date startDate;
    private String title;
    private String token;
    private Number priority;
    private String conditionRuleExp;
    private Number tokenAge;
    private boolean active;
    private Date endDate;
    private ArrayList<InterstitialDetailsResult> interstitials;

}
