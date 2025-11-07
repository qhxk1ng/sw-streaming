package com.smallworlds.entity.catalog.category.dao.data;

public class Category {
    public String id;
    public String parentId;
    public String icon;
    public boolean useBundle;
    public Number orderIndex;
    public String name;
    public boolean active;

    public Category() {
    }

    public Category(String id, String parentId, String icon, boolean useBundle, Number orderIndex, String name, boolean active) {
        this.id = id;
        this.parentId = parentId;
        this.icon = icon;
        this.useBundle = useBundle;
        this.orderIndex = orderIndex;
        this.name = name;
        this.active = active;
    }
}
