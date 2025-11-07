package com.smallworlds.widget.spintowin.core.external.result;

import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.widget.spintowin.model.SpinPrizeWinner;

import java.util.ArrayList;

public class RecentWinnersResult extends ServiceResult {
    public ArrayList<SpinPrizeWinner> recentWinners;

    public RecentWinnersResult() {
        this.recentWinners = new ArrayList<>();
    }

    public RecentWinnersResult(ArrayList<SpinPrizeWinner> recentWinners) {
        this.recentWinners = recentWinners;
    }
}
