package com.smallworlds.swds;

import com.smallworlds.daoimpl.AvatarsDaoImpl;
import com.smallworlds.service.result.ErrorResult;
import com.smallworlds.service.result.ListResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.StringResult;
import com.smallworlds.util.dsUtils;

import static com.smallworlds.service.errors.ErrorCodes.INVALID_PARAM;
import static com.smallworlds.service.errors.ErrorCodes.SESSION_EXPIRED;

public class outfit {
    public Object getOutfits(Object[] params) {
        if (dsUtils.invalidSession()) return new ErrorResult(SESSION_EXPIRED);
        String aid = dsUtils.aid();
        String uid = String.valueOf(dsUtils.uid());
        AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
        return new ListResult(avatarsDao.getOutfits(aid, uid));
//        return new StringResult();
    }
    public Object addOutfit(Object[] params) {
        // params[0] is timeconfig
        // params[1] is outfitconfig
        if (dsUtils.invalidSession()) return new ErrorResult(SESSION_EXPIRED);
        String aid = dsUtils.aid();
        if (params.length != 2) return new ServiceResult(false, INVALID_PARAM);
        String outfitConfig = String.valueOf(params[1]);
        AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
        return new StringResult(avatarsDao.addOutfit(aid, outfitConfig));
    }
    public Object updateOutfit(Object[] params) {
        String outfitID = String.valueOf(params[1]);
        String outfitConfig = String.valueOf(params[2]);
        if (dsUtils.invalidSession()) return new ErrorResult(SESSION_EXPIRED);
        if (params.length != 3) return new ServiceResult(false, INVALID_PARAM);
        AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
        avatarsDao.updateOutfit(outfitID, outfitConfig);
        return new ServiceResult();
    }
    public Object deleteOutfit(Object[] params) {
        String outfitID = String.valueOf(params[1]);
        if (dsUtils.invalidSession()) return new ErrorResult(SESSION_EXPIRED);
        if (params.length != 2) return new ServiceResult(false, INVALID_PARAM);
        AvatarsDaoImpl avatarsDao = new AvatarsDaoImpl();
        avatarsDao.deleteOutfit(outfitID);
        return new ServiceResult();
    }
}
