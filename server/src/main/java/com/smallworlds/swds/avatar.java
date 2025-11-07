package com.smallworlds.swds;

import com.smallworlds.daoimpl.AvatarsDaoImpl;
import com.smallworlds.daoimpl.SpacesDaoImpl;
import com.smallworlds.daoimpl.UserDaoImpl;
import com.smallworlds.entities.Spaces;
import com.smallworlds.entities.User;
import com.smallworlds.entity.avatar.external.amf.result.ChoosenAvatarResult;
import com.smallworlds.service.result.*;
import com.smallworlds.util.HttpUtil;
import com.smallworlds.util.dsUtils;
import org.jooq.types.UInteger;
import org.red5.io.amf3.ByteArray;
import org.red5.logging.Red5LoggerFactory;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import static com.smallworlds.db.api.Tables.AVATARS;
import static com.smallworlds.db.api.Tables.USERS;
import static com.smallworlds.service.errors.ErrorCodes.*;
import static com.smallworlds.swds.space.spaceInfoResult;
import static com.smallworlds.util.ConnectionConfiguration.LOCAL;
import static com.smallworlds.util.dsUtils.bytesToHex;

public class avatar {
    private final Logger log = Red5LoggerFactory.getLogger(avatar.class);
    public Object chooseAvatar(Object[] params) {
        if (params == null) {
            // user does not have a pet...
            return new ServiceResult(false);
        }
        if (params.length == 2) {
            IConnection conn = Red5.getConnectionLocal();
            String session = String.valueOf( conn.getAttribute("session"));
            UserDaoImpl user = new UserDaoImpl();
            User loggedInUser = UserDaoImpl.selectBySWSID(session);
            assert loggedInUser != null;
            String userId = String.valueOf(loggedInUser.getId());
            UInteger uid = UInteger.valueOf(loggedInUser.getId());

            String aid = String.valueOf(UserDaoImpl.getUserByIdString(uid, USERS.DEFAULTAVATAR));
            if (Objects.equals(aid, String.valueOf(params[1]))) {
                System.out.println("aid matches");
            }
            else {
                return new ServiceResult(false);
            }
            // user has an aid
//            String aid = (String) params[1];
            log.info("aid: {}", aid);
            return new ChoosenAvatarResult(aid, String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.FULLNAME)), String.valueOf(AvatarsDaoImpl.getAvatarByIdInt(aid, AVATARS.NAMEINSTANCE)), String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.FIRSTNAME)),
                    String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.LASTNAME)), "Y", String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.HEADPOSTFIX)), String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.SNAPSHOTPOSTFIX)),
                    String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.HEADPOSTFIX)), String.valueOf(AvatarsDaoImpl.getAvatarByIdInt(aid, AVATARS.HOMESPACEID)), 22000, String.valueOf(AvatarsDaoImpl.getAvatarByIdString(aid, AVATARS.CONFIG)), new Object[0], AvatarsDaoImpl.getArtifacts(aid));

        }
        return new ServiceResult(false);
    }

    public Object getAvatarHomeSpaceInfo(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 2) {
            if (dsUtils.invalidSession()) return new ServiceResult(false);

            String avatarName =  String.valueOf(params[1]);
            Spaces space = SpacesDaoImpl.selectByAvatarName(avatarName);
            return spaceInfoResult(space);
        }
        return new ServiceResult(false);
    }
    public Object saveAvatar(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 10) {
            if (dsUtils.invalidSession()) return new ServiceResult(false);

            String avatarId =  String.valueOf(params[1]);
//            String avatarFName =  String.valueOf(params[2]);
//            String avatarLName =  String.valueOf(params[3]);
            String config =  String.valueOf(params[5]);
            ByteArray headPostfix = (ByteArray) params[6];
            ByteArray snapshotPostfix =  (ByteArray) params[7];
            ByteArray thumbPostfix =  (ByteArray) params[8];

            String head = bytesToHex(headPostfix);
            String snap = bytesToHex(snapshotPostfix);
            String thumb = bytesToHex(thumbPostfix);
            HashMap<String, Object> param = new HashMap<>();
            param.put("head", head);
            param.put("thumb", thumb);
            param.put("snap", snap);
            param.put("config", config);
            
            //server url
            //https://stackoverflow.com/questions/1666052/java-https-client-certificate-authentication
            String url = LOCAL+"/api/avatar/updateFace/"+avatarId;
//            String url = "http://192.168.1.110:900/api/avatar/updateFace/"+avatarId;
            // static class "HttpUtility" with static method "newRequest(url,method,callback)"
            postRequest(param, url);
            return new ServiceResult();
        }
        return new ServiceResult(false);
    }

    public static void postRequest(HashMap<String, Object> param, String url) {
        HttpUtil.newRequest(url,HttpUtil.METHOD_POST,param, new HttpUtil.Callback() {
            @Override
            public void OnSuccess(String response) {
                // on success
                System.out.println("Server OnSuccess response="+response);
            }
            @Override
            public void OnError(int status_code, String message) {
                // on error
                System.out.println("Server OnError status_code="+status_code+" message="+message);
            }
        });
    }


    public Object choosePet(Object[] params) {
        if (params == null) {
            // user does not have a pet...
            return new ServiceResult(true);
        }
        if (params.length == 2) {
            // user has a pet

        }

    return new ServiceResult(false);
    }

    public Object getMyPets(Object[] params)
    {
        return new ServiceResult();
    }
    public Object getPetMemory(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 2) {
            if (dsUtils.invalidSession()) return new ServiceResult(false);
            String petId =  String.valueOf(params[1]);
            return new StringResult(AvatarsDaoImpl.getPetMemory(petId));
        }
        return new ServiceResult(false);
    }

    public Object viewMyBlocks(Object[] params)
    {
        return new UntypedRecordSetResult();
    }

    /*
     *  avatar.profile
     */
    public Object getOrderedDataTexts(Object[] params)
    {
        return new UntypedRecordSetResult();
    }
    public Object getOrderedDataFields(Object[] params)
    {
        return new UntypedRecordSetResult();
    }
    public Object getMyProfile(Object[] params)
    {
        return new UntypedRecordSetResult();
    }
    public Object viewMyAvatars(Object[] params)
    {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        UserDaoImpl user = new UserDaoImpl();
        User loggedInUser = user.selectBySWSID(session);
        assert loggedInUser != null;
        String aid = String.valueOf(UserDaoImpl.getUserByIdString(UInteger.valueOf(loggedInUser.getId()), USERS.DEFAULTAVATAR));
        int uid = loggedInUser.getId();
        //make an array
        Object[] avi = new Object[8];
        Object[] pet = new Object[8];
        Object[] npc = new Object[8];

        return new UntypedRecordSetResult(AvatarsDaoImpl.myAvatars(avi, pet, npc, uid, aid));
    }

    public Object viewAvatars(Object[] params)
    {
        //param[0] = timeconfig
        //param[1] = avatarid's, is an array of strings
//        Object avatarIds =  params[1].toString();
        ArrayList<String> recordSet = new ArrayList<>();
       // for all in params[1]
          for (Object avatarId : params[1].toString().split(",")) {
                //add to recordSet
                recordSet.add( avatarId.toString() );

//            recordSet.add( avatarId.toString() );


        }
          //print out recordSet
        //param[2] = ? not sure
        //param[3] = ? not sure
        return new UntypedRecordSetResult(AvatarsDaoImpl.viewAvatars(recordSet));
    }

    public Object addArtifact(Object[] params)
    {
        IConnection conn = Red5.getConnectionLocal();
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 4) {
            if (dsUtils.invalidSession()) return new ServiceResult(false); // session expired
            String artifactId = String.valueOf(params[1]);
            String visible = (Objects.equals(String.valueOf(params[2]), "true")) ? "Y" : "N";
            double ttl = Double.parseDouble(String.valueOf(params[3]));
            String session = String.valueOf(conn.getAttribute("session"));
            UserDaoImpl user = new UserDaoImpl();
            User loggedInUser = user.selectBySWSID(session);
            assert loggedInUser != null;
            String aid = String.valueOf(UserDaoImpl.getUserByIdString(UInteger.valueOf(loggedInUser.getId()), USERS.DEFAULTAVATAR));
            AvatarsDaoImpl.addArtifact(aid, artifactId, visible, ttl);

            return new ServiceResult();
        }
        return new ServiceResult(false);
    }
    public Object removeArtifact(Object[] params)
    {
        IConnection conn = Red5.getConnectionLocal();
        if (dsUtils.invalidSession()) return new ErrorResult(SESSION_EXPIRED); // session expired
        if (params == null) {
            // error
            return new ErrorResult(INVALID_PARAM);
        }
        if (params.length == 2) {
            String artifactId = String.valueOf(params[1]);
            String session = String.valueOf(conn.getAttribute("session"));
            UserDaoImpl user = new UserDaoImpl();
            User loggedInUser = UserDaoImpl.selectBySWSID(session);
            assert loggedInUser != null;
            String aid = String.valueOf(UserDaoImpl.getUserByIdString(UInteger.valueOf(loggedInUser.getId()), USERS.DEFAULTAVATAR));
            if (AvatarsDaoImpl.removeArtifact(aid, artifactId))
                return new ServiceResult();
            return new ServiceResult(false);
        }
        return new ServiceResult(false);
    }
    public Object getMyAvatarXPLevels(Object[] params)
    {

        String aid = String.valueOf(params[1]);
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        UserDaoImpl user = new UserDaoImpl();
        User loggedInUser = UserDaoImpl.selectBySWSID(session);
        if (dsUtils.invalidSession()) return new ErrorResult(2);
        // does aid match the user's aid?
        assert loggedInUser != null;
        if (Objects.equals(aid, String.valueOf(UserDaoImpl.getUserByIdString(UInteger.valueOf(loggedInUser.getId()), USERS.DEFAULTAVATAR))))
            return new DataResult(AvatarsDaoImpl.getMyAvatarXPLevels(aid));
        return new ErrorResult(AVATAR_XP_INVALID);
    }

    public Object updateAvatarConfig(Object[] params)
    {
        if (params == null) {
            // error
            return new ErrorResult(INVALID_PARAM);
        }
        if (params.length == 3) {
            if (dsUtils.invalidSession()) return new ErrorResult(SESSION_EXPIRED); // session expired
            String aid = String.valueOf(params[1]);
            String config = String.valueOf(params[2]);
            AvatarsDaoImpl.updateAvatarConfig(aid, config);
            return new ServiceResult();
        }
        return new ServiceResult(false);
    }
}
