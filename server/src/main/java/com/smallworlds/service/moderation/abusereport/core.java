package com.smallworlds.service.moderation.abusereport;

import com.smallworlds.service.result.StringResult;

public class core
{
    public static StringResult setAbuseReport(String abuseReportId)
    {
        StringResult result = new StringResult(abuseReportId);
//        result.setData(abuseReportId);
        return result;
    }
    public StringResult getUnreadAbuseReportCounts()
    {
        return setAbuseReport("0");
    }
}
