package com.smallworlds.entities.catalog;

import java.util.Date;

public class item_entries {
    private String id;
    private Number parentCategoryId;
    private String parentCategoryName;
    private Number categoryId;
    private String categoryName;
    private String icon;
    private Number orderIndex;
    private Number modelId;
    private Number cp;
    private boolean discounted;
    private boolean active;
    private Date startDate;
    private Date endDate;
    private String type;
    private String salePriceGold;
    private Number shareDiscount;
    private Number quantity;
    private Number repeatTime;

    public item_entries() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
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

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Number getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Number orderIndex) {
        this.orderIndex = orderIndex;
    }

    public Number getModelId() {
        return modelId;
    }

    public void setModelId(Number modelId) {
        this.modelId = modelId;
    }

    public Number getCp() {
        return cp;
    }

    public void setCp(Number cp) {
        this.cp = cp;
    }

    public boolean isDiscounted() {
        return discounted;
    }

    public void setDiscounted(boolean discounted) {
        this.discounted = discounted;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSalePriceGold() {
        return salePriceGold;
    }

    public void setSalePriceGold(String salePriceGold) {
        this.salePriceGold = salePriceGold;
    }

    public Number getShareDiscount() {
        return shareDiscount;
    }

    public void setShareDiscount(Number shareDiscount) {
        this.shareDiscount = shareDiscount;
    }

    public Number getQuantity() {
        return quantity;
    }

    public void setQuantity(Number quantity) {
        this.quantity = quantity;
    }

    public Number getRepeatTime() {
        return repeatTime;
    }

    public void setRepeatTime(Number repeatTime) {
        this.repeatTime = repeatTime;
    }
}
