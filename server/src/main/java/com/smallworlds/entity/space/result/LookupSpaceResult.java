package com.smallworlds.entity.space.result;

import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.server.Location;

import java.util.ArrayList;

public class LookupSpaceResult extends ServiceResult
{
    public ArrayList<Location> locations;
    public String ownerId;
    public String accessControl;
    public String spaceDesc;
    public String spaceId;
    public LookupSpaceResult()
    {
        super();
    }

    public LookupSpaceResult(ArrayList<Location> locations, String ownerId, String accessControl, String spaceDesc, String spaceId)
    {
        super();
        this.locations = locations;
        this.ownerId = ownerId;
        this.accessControl = accessControl;
        this.spaceDesc = spaceDesc;
        this.spaceId = spaceId;
    }

}
