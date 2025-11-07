package com.smallworlds.service.result;

public class IntegerResult extends ServiceResult {
    public Number value;

    public IntegerResult() {
        super();
    }

    public IntegerResult(Number value) {
        super();
        this.value = value;
    }
}
