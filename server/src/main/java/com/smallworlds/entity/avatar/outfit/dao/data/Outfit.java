package com.smallworlds.entity.avatar.outfit.dao.data;

import java.util.Date;

public class Outfit {
    public String id;
    public Date timeStamp;
    public String userId;
    public String data;

    public Outfit() {
        super();
    }
    public Outfit(String id, Date timeStamp, String userId, String data) {
        super();
        this.id = id;
        this.timeStamp = timeStamp;
        this.userId = userId;
        this.data = data;
    }
}
