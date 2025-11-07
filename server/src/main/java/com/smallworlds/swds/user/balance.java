package com.smallworlds.swds.user;

import com.smallworlds.entities.User;
import com.smallworlds.service.result.user.balance.AccountBalanceResult;
import com.smallworlds.util.dsUtils;
import org.red5.io.utils.ObjectMap;

public class balance
{
    public Object getMyAccountBalances(Object[] params) {
        dsUtils dsUtils = new dsUtils();
        User user = dsUtils.getUser();
        return new AccountBalanceResult(user.getGoldBalance(), user.getTokenBalance());
    }
}
