package com.smallworlds.entity.space.result;

import com.smallworlds.service.result.ServiceResult;

public class RoleResult extends ServiceResult
{
    public String roleDesc;
    public String spaceAccessControl;
    public boolean isShowroom;
    public boolean officer;
    public boolean edit;
    public boolean isMember;
    public boolean access;

    public RoleResult()
    {
        super();
    }
    public RoleResult(String roleDesc, String spaceAccessControl, boolean isShowroom, boolean officer, boolean edit, boolean isMember, boolean access)
    {
        super();
        this.roleDesc = roleDesc;
        this.spaceAccessControl = spaceAccessControl;
        this.isShowroom = isShowroom;
        this.officer = officer;
        this.edit = edit;
        this.isMember = isMember;
        this.access = access;
    }
}
