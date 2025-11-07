package com.smallworlds.swds;

import com.smallworlds.daoimpl.AvatarsDaoImpl;
import com.smallworlds.daoimpl.SpacesDaoImpl;
import com.smallworlds.daoimpl.UserDaoImpl;
import com.smallworlds.entities.Spaces;
import com.smallworlds.entities.User;
import com.smallworlds.entity.space.result.RoleResult;
import com.smallworlds.entity.space.result.SpaceInfoResult;
import com.smallworlds.service.result.*;
import com.smallworlds.service.result.rating.RatingResult;
import com.smallworlds.util.dsUtils;
import org.jooq.types.UInteger;
import org.jooq.types.ULong;
import org.red5.logging.Red5LoggerFactory;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.slf4j.Logger;

import static com.smallworlds.db.api.Tables.AVATARS;
import static com.smallworlds.db.api.Tables.USERS;

public class space {
    private final Logger log = Red5LoggerFactory.getLogger(space.class);
    public Object getLatestGroupEvents(Object[] params)
    {
        return new TypedRecordSetResult();
    }
    public Object getSpaceInfo(Object[] params)
    {
//        if (params == null || params.length < 2 || !(params[0] instanceof String) || !(params[1] instanceof String))
//            return new ServiceResult(false);
        if (params.length == 2 && !dsUtils.invalidSession()) {
            Spaces space = SpacesDaoImpl.selectById(Integer.parseInt(String.valueOf(params[1])));
            return spaceInfoResult(space);
        }
        return new ServiceResult(false);
    }
    public Object getSpaceInfoFromAlias(Object[] params)
    {
//        if (dsUtils.init()) return new ServiceResult(false);
        if (params.length == 2 && !dsUtils.invalidSession()) {
            String alias = String.valueOf(params[1]);
            Spaces space = SpacesDaoImpl.selectByAlias(alias);
            return spaceInfoResult(space);
        }
        return new ServiceResult(false);
    }

    public Object getSpaceAddress(Object[] params)
    {
        // error checking
        //  param[0] must be string &  param[1] must be a string & is param[2] a string or null?
        if (params == null || params.length < 2 || !(params[0] instanceof String) || !(params[1] instanceof String))
            return new ServiceResult(false);
        if (params.length == 3 && !dsUtils.invalidSession()){
            int spaceId =  Integer.parseInt(String.valueOf(params[1]));
            Spaces space = SpacesDaoImpl.selectById(spaceId);
            if (space.getAlias() != null && params[2] instanceof Boolean && (Boolean) params[2])
                return new StringResult("space/" + space.getAlias() + "/");
            return new StringResult("space/" + space.getId() + "/");
        }
        return new ServiceResult(false);
    }
    public static Object spaceInfoResult(Spaces space) {
        return new SpaceInfoResult(null, space.getDesc(), null, space.getAvatar_id(), String.valueOf(space.getOwner_id()), (Number) AvatarsDaoImpl.getAvatarByIdInt(space.getAvatar_id(),AVATARS.NAMEINSTANCE), null, space.getAccessControl(), String.valueOf(AvatarsDaoImpl.getAvatarByIdString(space.getAvatar_id(), AVATARS.FIRSTNAME)), space.getModel_type(), String.valueOf(AvatarsDaoImpl.getAvatarByIdString(space.getAvatar_id(), AVATARS.LASTNAME)), String.valueOf(space.getId()), space.getModel_source(), space.getName(), null, null, space.getConfig(),null,null,null,null,true,null,true,null,null,
                String.valueOf(space.getModelId()),null,null,space.isShowInPlacePanel(),null);
    }

    public Object getRole(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 2 && !dsUtils.invalidSession()){
            int spaceId = Integer.parseInt(String.valueOf(params[1]));
            Spaces space = SpacesDaoImpl.selectById(spaceId);
            // TODO
            return new RoleResult("Owner", space.getAccessControl(), false, true, true, true, true);
        }
        return new ServiceResult(false);
    }

    public Object getSpaceRating(Object[] params)
    { // No longer supported in newer versions of SmallWorlds!
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 2 && !dsUtils.invalidSession()) {
            return new RatingResult();
        }
        return new ServiceResult(false);
    }

    public Object isSpaceFavorite(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 2 && !dsUtils.invalidSession()){
            int spaceId = Integer.parseInt(String.valueOf(params[1]));
            IConnection conn = Red5.getConnectionLocal();
            String session = String.valueOf(conn.getAttribute("session"));
            UserDaoImpl user = new UserDaoImpl();
            User loggedInUser = user.selectBySWSID(session);
            assert loggedInUser != null;
            String aid = String.valueOf(UserDaoImpl.getUserByIdString(UInteger.valueOf(loggedInUser.getId()), USERS.DEFAULTAVATAR));
            return new BooleanResult(SpacesDaoImpl.isFav(aid, ULong.valueOf(spaceId)));
        }
        return new ServiceResult(false);
    }

    public Object isSpaceOwner(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        if (params.length == 2 && !dsUtils.invalidSession()){
            int spaceId = Integer.parseInt(String.valueOf(params[1]));
            IConnection conn = Red5.getConnectionLocal();
            String session = String.valueOf(conn.getAttribute("session"));
            UserDaoImpl user = new UserDaoImpl();
            User loggedInUser = user.selectBySWSID(session);
            assert loggedInUser != null;
            String aid = String.valueOf(UserDaoImpl.getUserByIdString(UInteger.valueOf(loggedInUser.getId()), USERS.DEFAULTAVATAR));
            return new BooleanResult(SpacesDaoImpl.isOwner(aid, ULong.valueOf(spaceId)));
        }
        return new ServiceResult(false);
    }

    //TODO
    public Object getLatestEvents(Object[] params)
    {
        return new TypedRecordSetResult();
    }
    public Object viewMyFavSpaces(Object[] params)
    {
        if (params.length == 3 && !dsUtils.invalidSession())
            return new RecordSetResult(SpacesDaoImpl.getFavs(dsUtils.aid()));
        return new ServiceResult(false);
    }
    public Object addSpaceToFav(Object[] params)
    {
        if (params.length == 2 && !dsUtils.invalidSession()) {
            int spaceId = Integer.parseInt(String.valueOf(params[1]));
            SpacesDaoImpl.addFav(dsUtils.aid(), ULong.valueOf(spaceId));
            return new ServiceResult(true);
        }
        return new ServiceResult(false);
    }
    public Object removeSpaceFromFav(Object[] params)
    {
        if (params.length == 2 && !dsUtils.invalidSession()) {
            int spaceId = Integer.parseInt(String.valueOf(params[1]));
            SpacesDaoImpl.removeFav(dsUtils.aid(), ULong.valueOf(spaceId));
            return new ServiceResult(true);
        }
        return new ServiceResult(false);
    }
    public Object viewMySpaces(Object[] params)
    {
        if (params.length == 3 && !dsUtils.invalidSession()) {
            return new TypedRecordSetResult(SpacesDaoImpl.getMySpaces(UInteger.valueOf(dsUtils.uid()), dsUtils.aid()));
        }
        return new ServiceResult(false);
    }

    public Object makeNewHomeSpace(Object[] params)
    {
        if (params.length == 2 && !dsUtils.invalidSession()) {
            int spaceId = Integer.parseInt(String.valueOf(params[1]));
            SpacesDaoImpl.makeHomeSpace(dsUtils.aid(), spaceId);
            return new ServiceResult(true);
        }
        return new ServiceResult(false);
    }
    public Object viewForSaleSpaces(Object[] params)
    {
        if (params.length == 3 && !dsUtils.invalidSession())
            return new TypedRecordSetResult(SpacesDaoImpl.getForSaleSpaces(dsUtils.aid()));
        return new ServiceResult(false);
    }

    //TODO
    public Object updateSpaceSale(Object[] params)
    {
        return new ServiceResult(true);
    }
    public Object searchSpaces(Object[] params)
    {
        if (params.length == 2 && !dsUtils.invalidSession()) {
            String search = String.valueOf(params[1]);
            return new TypedRecordSetResult(SpacesDaoImpl.searchSpaces(search));
        }
        return new ServiceResult(false);
    }
    public Object searchSpacesAdv(Object[] params)
    {
//        if (params.length == 3 && !dsUtils.init()) {
//            String search = String.valueOf(params[1]);
//            return new TypedRecordSetResult(SpacesDaoImpl.searchSpacesAdvanced(search));
//        }
        return new ServiceResult(false);
    }
    public Object purchaseSpace(Object[] params)
    {
//        if (params.length == 2 && !dsUtils.init()) {
//            int spaceId = Integer.parseInt(String.valueOf(params[1]));
//            SpacesDaoImpl.purchaseSpace(dsUtils.aid(), spaceId);
//            return new ServiceResult(true);
//        }
        return new ServiceResult(false);
    }

    public Object viewSpacesIEdit(Object[] params)
    {
        if (params.length == 0 && !dsUtils.invalidSession()) {
            //TODO implement space Roles, but for now just show their own spaces..
            return new TypedRecordSetResult(SpacesDaoImpl.getMySpaces(UInteger.valueOf(dsUtils.uid()), dsUtils.aid()));
        }
        return new ServiceResult(false);
    }
    public Object getspaceItems(Object[] params)
    {
//        if (params.length == 2 && !dsUtils.init()) {
//            int spaceId = Integer.parseInt(String.valueOf(params[1]));
//            return new TypedRecordSetResult(SpacesDaoImpl.getSpaceItems(ULong.valueOf(spaceId)));
//        }
        return new ServiceResult(false);
    }

    public Object saveSpaceSnapshot(Object[] params)
    {
        if (params.length == 6 && !dsUtils.invalidSession()) {
            int spaceId = Integer.parseInt(String.valueOf(params[1]));
            String source = String.valueOf(params[2]);
            String thumb = String.valueOf(params[3]);
            return SpacesDaoImpl.saveSpaceSnapshot(dsUtils.uid(), spaceId, source, thumb);
        }
        return new ServiceResult(false);
    }

}
