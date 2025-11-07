package com.smallworlds.entity.avatar.profile.core.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

import java.util.ArrayList;
import java.util.Date;

public class AvatarProfileResult extends ServiceResult {
    public Date joinDate;
    // dataField
    public String avatarId;
    public boolean hasAuthenticator;
    public ArrayList<Object> dataTexts;

    public AvatarProfileResult() {
        super();
    }

}
