package com.smallworlds.entities.catalog;

public class categories {
    private Number id;
    private String name;
    private boolean active;
    private boolean isManuallyControlled;
    private boolean isControlledByPopularity;
    private String type;
    private String iconUrl;
    private Number parentId;
    private String parentName;
    private Long children;
    private Number orderIndex;
    private boolean sortsByOrderIndex;
    private boolean sortsAlphabetically;
    private boolean hasSeparator;

    public categories() {
    }

    public Number getId() {
        return id;
    }

    public void setId(Number id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isManuallyControlled() {
        return isManuallyControlled;
    }

    public void setManuallyControlled(boolean manuallyControlled) {
        isManuallyControlled = manuallyControlled;
    }

    public boolean isControlledByPopularity() {
        return isControlledByPopularity;
    }

    public void setControlledByPopularity(boolean controlledByPopularity) {
        isControlledByPopularity = controlledByPopularity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public Number getParentId() {
        return parentId;
    }

    public void setParentId(Number parentId) {
        this.parentId = parentId;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public Long getChildren() {
        return children;
    }

    public void setChildren(Long children) {
        this.children = children;
    }

    public Number getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Number orderIndex) {
        this.orderIndex = orderIndex;
    }

    public boolean isSortsByOrderIndex() {
        return sortsByOrderIndex;
    }

    public void setSortsByOrderIndex(boolean sortsByOrderIndex) {
        this.sortsByOrderIndex = sortsByOrderIndex;
    }

    public boolean isSortsAlphabetically() {
        return sortsAlphabetically;
    }

    public void setSortsAlphabetically(boolean sortsAlphabetically) {
        this.sortsAlphabetically = sortsAlphabetically;
    }

    public boolean isHasSeparator() {
        return hasSeparator;
    }

    public void setHasSeparator(boolean hasSeparator) {
        this.hasSeparator = hasSeparator;
    }
}
