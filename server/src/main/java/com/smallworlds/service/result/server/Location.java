package com.smallworlds.service.result.server;

public class Location {
    public Location() {
    }
    public Number visitors;
    public Number instanceId;
    public Number maxVisitors;
    public String hostname;
    public Boolean starve;
    public Location(Number visitors, Number instanceId, Number maxVisitors, String hostname, Boolean starve)
    {
        this.visitors = visitors;
        this.instanceId = instanceId;
        this.maxVisitors = maxVisitors;
        this.hostname = hostname;
        this.starve = starve;
    }
}
