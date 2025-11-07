package com.smallworlds.entity.avatar.profile.datatext.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

public class DataTextResult extends ServiceResult {
    public String id;
    public String desc;
    public Number maxChars;

    public DataTextResult() {
        super();
    }

    public DataTextResult(String id, String desc, Number maxChars) {
        super();
        this.id = id;
        this.desc = desc;
        this.maxChars = maxChars;
    }



}
