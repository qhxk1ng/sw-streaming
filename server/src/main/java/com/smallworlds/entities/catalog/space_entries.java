package com.smallworlds.entities.catalog;

import java.util.Date;

public class space_entries {
    private Number id;
    private Number parentCategoryId;
    private String parentCategoryName;
    private Number categoryId;
    private String categoryName;
    private Number orderIndex;
    private Number spaceId;
    private boolean spaceBlocked;
    private Number repeatTime;
    private Number numUsers;
    private boolean active;
    private Date startDate;
    private Date endDate;

    public space_entries() {
    }

    public Number getId() {
        return id;
    }

    public void setId(Number id) {
        this.id = id;
    }

    public Number getParentCategoryId() {
        return parentCategoryId;
    }

    public void setParentCategoryId(Number parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }

    public String getParentCategoryName() {
        return parentCategoryName;
    }

    public void setParentCategoryName(String parentCategoryName) {
        this.parentCategoryName = parentCategoryName;
    }

    public Number getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Number categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Number getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Number orderIndex) {
        this.orderIndex = orderIndex;
    }

    public Number getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(Number spaceId) {
        this.spaceId = spaceId;
    }

    public boolean isSpaceBlocked() {
        return spaceBlocked;
    }

    public void setSpaceBlocked(boolean spaceBlocked) {
        this.spaceBlocked = spaceBlocked;
    }

    public Number getRepeatTime() {
        return repeatTime;
    }

    public void setRepeatTime(Number repeatTime) {
        this.repeatTime = repeatTime;
    }

    public Number getNumUsers() {
        return numUsers;
    }

    public void setNumUsers(Number numUsers) {
        this.numUsers = numUsers;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
}
