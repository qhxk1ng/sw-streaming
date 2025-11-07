package com.smallworlds.service.result.user.balance;

import com.smallworlds.service.result.ServiceResult;

public class AccountBalanceResult extends ServiceResult {
    public Number gold;
    public Number tokens;

    public AccountBalanceResult() {
        super();
    }

    public AccountBalanceResult(Number gold, Number tokens) {
        super();
        this.gold = gold;
        this.tokens = tokens;
    }



}
