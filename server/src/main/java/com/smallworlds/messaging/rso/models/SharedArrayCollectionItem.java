package com.smallworlds.messaging.rso.models;

import org.red5.io.utils.ObjectMap;

public class SharedArrayCollectionItem extends ObjectMap<String, Object>{
    public String uid;
    public String cid;

    public SharedArrayCollectionItem(){super();}
    public SharedArrayCollectionItem(String uid, String cid)
    {
        super();
        super.put("uid", uid);
        super.put("cid", cid);
    }



}
