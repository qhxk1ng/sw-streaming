package com.smallworlds.swds;

import com.smallworlds.daoimpl.SpacesDaoImpl;
import com.smallworlds.daoimpl.UserDaoImpl;
import com.smallworlds.entities.Spaces;
import com.smallworlds.entity.space.result.LookupSpaceResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.server.Location;
import com.smallworlds.util.dsUtils;
import org.jooq.types.UInteger;

import java.util.ArrayList;

import static com.smallworlds.db.api.Tables.USERS;

public class ls {
    public Object lookupSpace(Object[] params) {
//        if (dsUtils.init()) return new ServiceResult(false);
        if (params.length == 3 && !dsUtils.invalidSession()){
            String spaceId = String.valueOf(params[1]);
            Spaces space = SpacesDaoImpl.selectById(Integer.parseInt(spaceId));
            ArrayList<Location> locations = new ArrayList<>();
            locations.add(new Location(0, 0,20, String.valueOf(UserDaoImpl.getUserByIdString(UInteger.valueOf(dsUtils.uid()), USERS.SERVERIP)), false));
            return new LookupSpaceResult(locations, String.valueOf(space.getOwner_id()), space.getAccessControl(), space.getDesc(), String.valueOf(space.getId()));
        }
        return new ServiceResult(false);
    }


}
