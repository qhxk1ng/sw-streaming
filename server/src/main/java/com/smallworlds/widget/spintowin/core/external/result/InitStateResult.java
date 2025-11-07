package com.smallworlds.widget.spintowin.core.external.result;

import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.widget.spintowin.model.SpinPrizeCategory;
import com.smallworlds.widget.spintowin.model.SpinPrizeWinner;

import java.util.ArrayList;
import java.util.Date;

public class InitStateResult extends ServiceResult{
    public Date currentTime = new Date();
    public ArrayList<SpinPrizeCategory> deluxePrizes;
    public Number deluxeSpinsRemaining;
    public Number cooldownTimeRemaining;

    public InitStateResult() {
    }

    public InitStateResult(ArrayList<SpinPrizeWinner> recentWinners, ArrayList<SpinPrizeCategory> deluxePrizes, Number deluxeSpinsRemaining, Number cooldownTimeRemaining) {
        super();
        //        this.recentWinners = recentWinners;
        this.deluxePrizes = deluxePrizes;
        this.deluxeSpinsRemaining = deluxeSpinsRemaining;
        this.cooldownTimeRemaining = cooldownTimeRemaining;
    }





}
