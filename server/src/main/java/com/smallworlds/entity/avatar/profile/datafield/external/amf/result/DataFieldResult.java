package com.smallworlds.entity.avatar.profile.datafield.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

import java.util.ArrayList;

public class DataFieldResult extends ServiceResult {
    public String id;
    public String desc;
    public String tooltipSelf;
    public String defaultIconUrl;
    public String tooltipOthers;
    public ArrayList<DataFieldOptionResult> options;

}
