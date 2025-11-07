package com.smallworlds.communication.filter.external.amf.data;

import com.smallworlds.communication.filter.dao.data.Filter;
import com.smallworlds.service.result.ServiceResult;

import java.util.ArrayList;

public class FilterListResult extends ServiceResult
{
    public ArrayList<Filter> filters;

    public FilterListResult() {
        super();
    }

    public FilterListResult( ArrayList<Filter> filters) {
        super();
        this.filters = filters;
    }

}
