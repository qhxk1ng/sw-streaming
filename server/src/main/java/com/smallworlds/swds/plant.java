package com.smallworlds.swds;

import com.smallworlds.entities.User;
import com.smallworlds.service.errors.ErrorCodes;
import com.smallworlds.service.result.ErrorResult;
import com.smallworlds.util.dsUtils;
import com.smallworlds.widget.farm.plant.core.external.result.InitializePanelResult;
import com.smallworlds.widget.farm.plant.core.external.result.PlanterTransactionResult;

import java.util.Date;

public class plant {
    public Object initializePanel(Object[] params) {
        User loggedInUser = dsUtils.getUser();
        if (dsUtils.invalidSession()) return new ErrorResult(2);
        return new InitializePanelResult(new Date(), loggedInUser.getTokenBalance(), loggedInUser.getGoldBalance());
    }

    public Object sowFromModel(Object[] params) {
        if (dsUtils.invalidSession()) return new ErrorResult(2);
        if (params.length < 5)
            return new ErrorResult(ErrorCodes.INVALID_PARAM);
        String aid = (String) params[1];
        boolean sow = (boolean) params[2];
        String itemId = (String) params[3];
        String modelId = (String) params[4];
        return new PlanterTransactionResult();
    }

}
