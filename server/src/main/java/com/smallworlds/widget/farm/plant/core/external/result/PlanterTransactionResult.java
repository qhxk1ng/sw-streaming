package com.smallworlds.widget.farm.plant.core.external.result;

public class PlanterTransactionResult extends PlanterResult {
    public Number goldBalance;
    public Number tokensBalance;

    public PlanterTransactionResult() {
        super();
    }

    public PlanterTransactionResult(Number goldBalance, Number tokensBalance) {
        super();
        this.goldBalance = goldBalance;
        this.tokensBalance = tokensBalance;
    }
}
