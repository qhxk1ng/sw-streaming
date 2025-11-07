package com.smallworlds.swds;

import com.smallworlds.communication.filter.external.amf.data.FilterListResult;
import org.red5.logging.Red5LoggerFactory;
import org.slf4j.Logger;

public class filter
{
    private final Logger log = Red5LoggerFactory.getLogger(filter.class);

    public Object getActiveFilters(Object[] params)
    {
        return new FilterListResult();
    }
}
