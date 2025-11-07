package com.smallworlds.service.result.user;

import javax.json.JsonObject;

public class UserPhotoData {
    public JsonObject jsonData;
    public UserPhotoData() {
        super();
    }

    public JsonObject getJsonData() {
        return jsonData;
    }

    public void setJsonData(JsonObject jsonData) {
        this.jsonData = jsonData;
    }
}
