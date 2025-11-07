package com.smallworlds.widget.content.result;

import com.smallworlds.service.result.ServiceResult;

public class ContentResult extends ServiceResult {

    public String content;

    public ContentResult(String content) {
        this.content = content;
    }


}
