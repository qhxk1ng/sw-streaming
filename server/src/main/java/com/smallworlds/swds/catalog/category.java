package com.smallworlds.swds.catalog;

import com.smallworlds.daoimpl.CatalogDaoImpl;
import com.smallworlds.service.result.ListResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.TypedListResult;
import com.smallworlds.util.dsUtils;

import java.util.ArrayList;

public class category {

    public Object getActiveSpaceCategoryTree(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        else {
            if (dsUtils.invalidSession()) return new ServiceResult(false);
            ArrayList<Object> categories = CatalogDaoImpl.getCategories("space");
            return new TypedListResult(categories);
        }
    }

    public Object getAllActiveCategories(Object[] params)
    {
        if (params == null) {
            // error
            return new ServiceResult(false);
        }
        else {
            if (dsUtils.invalidSession()) return new ServiceResult(false);
            ArrayList<Object> categories = CatalogDaoImpl.getCategories("item");
            return new ListResult(categories);
        }
    }
}
