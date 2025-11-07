package com.smallworlds.service.result;

public class ErrorResult extends ServiceResult {
    public int code;

    public ErrorResult(int code) {
        super(false);
        this.code = code;
    }
}
