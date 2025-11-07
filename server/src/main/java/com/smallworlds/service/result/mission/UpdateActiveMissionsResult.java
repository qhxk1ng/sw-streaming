package com.smallworlds.service.result.mission;

import com.smallworlds.service.result.ServiceResult;

import java.util.ArrayList;

public class UpdateActiveMissionsResult extends ServiceResult {
    public ArrayList expiredMissions;
    public ArrayList newActiveMissions;
}
