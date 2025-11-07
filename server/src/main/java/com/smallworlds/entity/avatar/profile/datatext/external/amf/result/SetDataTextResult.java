package com.smallworlds.entity.avatar.profile.datatext.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

public class SetDataTextResult extends ServiceResult {
    public String id;
    public String value;

    public SetDataTextResult()
    {
        super();
    }

    public SetDataTextResult(String id, String value) {
        super();
        this.id = id;
        this.value = value;
    }


}
