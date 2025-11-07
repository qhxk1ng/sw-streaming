package com.smallworlds.swds.user;

import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.user.UserPhotoData;
import com.smallworlds.service.result.user.UserPhotoResult;
import com.smallworlds.util.HttpUtil;
import com.smallworlds.util.dsUtils;
import org.red5.io.amf3.ByteArray;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;

import javax.json.Json;
import javax.json.JsonObject;
import java.util.Date;
import java.util.HashMap;

import static com.smallworlds.util.ConnectionConfiguration.WEBSITE;
import static com.smallworlds.util.dsUtils.bytesToHex;
import static java.lang.Thread.sleep;

public class camera extends MultiThreadedApplicationAdapter {
    public Object savePhoto(Object[] params) throws Exception {
        if (!dsUtils.invalidSession() && params != null )
        {
            ByteArray photo = (ByteArray) params[0];
            if (photo != null)
            {
                String aid = dsUtils.aid();
                int uid = dsUtils.uid();
                HashMap<String, Object> param = new HashMap<>();
                param.put("aid", aid);
                param.put("uid", uid);
                param.put("session", dsUtils.swsId());
                param.put("photo", bytesToHex(photo));
                String url = WEBSITE+"/api/user/save/photo/";
                UserPhotoData result = new UserPhotoData();

                HttpUtil.newRequest(url,HttpUtil.METHOD_POST,param, new HttpUtil.Callback() {
                    @Override
                    public void OnSuccess(String response) {
                            result.setJsonData(Json.createReader(new java.io.StringReader(response)).readObject());
                    }
                    @Override
                    public void OnError(int status_code, String message) {
                        // on error
                        System.out.println("Server OnError status_code="+status_code+" message="+message);
                    }
                }
                );
                sleep(1000);
                JsonObject json = result.getJsonData();
                return new UserPhotoResult(json.getString("id"), json.getString("userId"),
                    json.getString("avatarId"), json.getString("photoUrl"), json.getString("thumbUrl"),
                    new Date()
            );

            }
        }
        return new ServiceResult(false);
    }

}


