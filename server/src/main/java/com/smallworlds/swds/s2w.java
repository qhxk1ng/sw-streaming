package com.smallworlds.swds;

import com.smallworlds.daoimpl.UserDaoImpl;
import com.smallworlds.daoimpl.s2wDaoImpl;
import com.smallworlds.entities.User;
import com.smallworlds.service.result.ErrorResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.util.dsUtils;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;

public class s2w {
    public Object getInitState(Object[] params)
    {
        if (dsUtils.invalidSession()) return new ErrorResult(2);
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        UserDaoImpl user = new UserDaoImpl();
        User loggedInUser = user.selectBySWSID(session);
        return s2wDaoImpl.getInitState(new Object[]{loggedInUser});
    }

    public Object getSpinPrices(Object[] params)
    {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        UserDaoImpl user = new UserDaoImpl();
        User loggedInUser = user.selectBySWSID(session);
        if (dsUtils.invalidSession()) return new ErrorResult(2);
        return s2wDaoImpl.getSpinPrices(new Object[]{loggedInUser});
    }

    public Object purchaseDeluxeSpins(Object[] params)
    {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        UserDaoImpl user = new UserDaoImpl();
        User loggedInUser = user.selectBySWSID(session);
        if (dsUtils.invalidSession()) return new ErrorResult(2);
        int spins = Integer.parseInt(String.valueOf(params[1]));
        return s2wDaoImpl.purchaseDeluxeSpins(new Object[]{loggedInUser});
    }

    public Object getFreePrize(Object[] params)
    {
        IConnection conn = Red5.getConnectionLocal();
        String session = String.valueOf(conn.getAttribute("session"));
        UserDaoImpl user = new UserDaoImpl();
        User loggedInUser = user.selectBySWSID(session);
        if (dsUtils.invalidSession()) return new ErrorResult(2);
        // $user = Users::find(session('user'));
       return s2wDaoImpl.getFreePrize(new Object[]{loggedInUser});
    }

    public Object getDeluxePrize(Object[] params)
    {
        return new ServiceResult();
    }
}
