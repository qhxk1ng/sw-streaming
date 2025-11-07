package com.smallworlds.catalog.category.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

public class CatalogCategoryResult extends ServiceResult
{

    public Number orderIndex;
    public String iconUrl;
    public Boolean isManuallyControlled;
    public Object[] children;
    public Boolean hasSeparator;
    public String type;
    public Boolean sortsByOrderIndex;
    public Boolean sortsAlphabetically;
    public String id;
    public String parentId;
    public String name;
    public Boolean isControlledByPopularity;
    public Boolean active;
    public String parentName;

    public CatalogCategoryResult()
    {
        super();
    }

    public CatalogCategoryResult(Number orderIndex, String iconUrl, Boolean isManuallyControlled, Object[] children, Boolean hasSeparator, String type, Boolean sortsByOrderIndex, Boolean sortsAlphabetically, String id, String parentId, String name, Boolean isControlledByPopularity, Boolean active, String parentName)
    {
        super();
        this.orderIndex = orderIndex;
        this.iconUrl = iconUrl;
        this.isManuallyControlled = isManuallyControlled;
        this.children = children;
        this.hasSeparator = hasSeparator;
        this.type = type;
        this.sortsByOrderIndex = sortsByOrderIndex;
        this.sortsAlphabetically = sortsAlphabetically;
        this.id = id;
        this.parentId = parentId;
        this.name = name;
        this.isControlledByPopularity = isControlledByPopularity;
        this.active = active;
        this.parentName = parentName;
    }
}
