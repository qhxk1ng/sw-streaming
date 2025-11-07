package com.smallworlds.service.result;

public class ServiceResult  {

    public boolean success;
     String command;
     Object code;
//    protected ObjectMap<Object, Object> result = new ObjectMap<>();
    // Class.forName("com.smallworlds.service.result.ServiceResult");
    public ServiceResult()
    {
        this.success = true;
    }

    public ServiceResult(String command) {
        this.success = true;
        this.command = command;
    }
    public ServiceResult(boolean success)
    {
        this.success = success;
    }

    public ServiceResult(boolean success, String command)
    {
        this.success = success;
        this.command = command;
    }
    public ServiceResult(boolean success, Object code)
    {
        this.success = success;
        this.code = code;
    }
    public ServiceResult(boolean success, Object code, String command)
    {
        this.success = success;
        this.code = code;
        this.command = command;
    }

}
