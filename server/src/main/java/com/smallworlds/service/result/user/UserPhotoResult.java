package com.smallworlds.service.result.user;

import com.smallworlds.service.result.ServiceResult;

import java.util.Date;

public class UserPhotoResult extends ServiceResult {
    public String id;
    public String userId;
    public String avatarId;
    public String photoUrl;
    public String thumbUrl;
    public Date timestamp;

    public UserPhotoResult() {
        super();
    }

    public UserPhotoResult(String id, String userId, String avatarId, String photoUrl, String thumbUrl, Date timestamp) {
        super();
        this.id = id;
        this.userId = userId;
        this.avatarId = avatarId;
        this.photoUrl = photoUrl;
        this.thumbUrl = thumbUrl;
        this.timestamp = timestamp;
    }


}
