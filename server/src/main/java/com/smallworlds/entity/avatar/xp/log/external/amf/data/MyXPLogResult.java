package com.smallworlds.entity.avatar.xp.log.external.amf.data;

import java.util.Date;

public class MyXPLogResult {
    public String xpTypeId;
    public Date timestamp;
    public String desc;
    public Number value;

    public MyXPLogResult() {
        super();
    }

    public MyXPLogResult(String xpTypeId, Date timestamp, String desc, Number value) {
        super();
        this.xpTypeId = xpTypeId;
        this.timestamp = timestamp;
        this.desc = desc;
        this.value = value;
    }

}
