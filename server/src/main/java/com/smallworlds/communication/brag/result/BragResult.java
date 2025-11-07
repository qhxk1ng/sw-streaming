package com.smallworlds.communication.brag.result;

import com.smallworlds.service.result.ServiceResult;
import org.red5.io.utils.ObjectMap;

public class BragResult extends ServiceResult {
    public ObjectMap<Object,Object> brags; // change this to class of brag data

    public BragResult()
    {
        super();
    }
}
