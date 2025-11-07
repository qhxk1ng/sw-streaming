package com.smallworlds.entities;


import java.math.BigDecimal;

public class Items
{
    //avatar_items
    private String item_id;
	private String item_cid;
	private String space_bounds;
	private int avatar_id;
	private double space_x;
	private double space_y;
	private double space_z;
	private String edit;
	private String move;
	private String model_source;
	private boolean gridActive;
	private String parentItemId;
	private String state;
	private String animation;
	private int model_id;
	private String model_icon;
	private String model_desc;
	private String model_tags;
	private String path;
	private String attributes;
	private String attributes_secondary;
	private boolean coolDown;
	private boolean duration;

	private BigDecimal model_price_gold;

	private BigDecimal price;
	private BigDecimal priceTokens;
	private Long model_price_tokens;

	private String item_config;
    public Items()
    {

    }
	public String getItem_id() {
		return item_id;
	}
	public void setItem_id(String item_id) {
		this.item_id = item_id;
	}
	public String getItem_cid() {
		return item_cid;
	}
	public void setItem_cid(String item_cid) {
		this.item_cid = item_cid;
	}
	public String getSpace_bounds() {
		return space_bounds;
	}
	public void setSpace_bounds(String space_bounds) {
		this.space_bounds = space_bounds;
	}
	public int getAvatar_id() {
		return avatar_id;
	}
	public void setAvatar_id(int avatar_id) {
		this.avatar_id = avatar_id;
	}
	public void setModel_id(int model_id) {
		this.model_id = model_id;
	}
	public int getModel_id() {
		return model_id;
	}
	public double getSpace_x() {
		return space_x;
	}
	public void setSpace_x(double space_x) {
		this.space_x = space_x;
	}
	public double getSpace_y() {
		return space_y;
	}
	public void setSpace_y(double space_y) {
		this.space_y = space_y;
	}
	public double getSpace_z() {
		return space_z;
	}
	public void setSpace_z(double space_z) {
		this.space_z = space_z;
	}
	public String getEdit() {
		return edit;
	}
	public void setEdit(String edit) {
		this.edit = edit;
	}
	public String getMove() {
		return move;
	}
	public void setMove(String move) {
		this.move = move;
	}
	public String getModel_source() {
		return model_source;
	}
	public void setModel_source(String model_source) {
		this.model_source = model_source;
	}
	public boolean isGridActive() {
		return gridActive;
	}
	public void setGridActive(boolean gridActive) {
		this.gridActive = gridActive;
	}
	public String getParentItemId() {
		return parentItemId;
	}
	public void setParentItemId(String parentItemId) {
		this.parentItemId = parentItemId;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getAnimation() {
		return animation;
	}
	public void setAnimation(String animation) {
		this.animation = animation;
	}
	public String getModel_desc() {
		return model_desc;
	}

	public void setModel_desc(String model_desc) {
		this.model_desc = model_desc;
	}

	public String getModel_tags() {
		return model_tags;
	}

	public void setModel_tags(String model_tags) {
		this.model_tags = model_tags;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getAttributes() {
		return attributes;
	}

	public void setAttributes(String attributes) {
		this.attributes = attributes;
	}


	public String getAttributes_secondary() {
		return attributes_secondary;
	}

	public void setAttributes_secondary(String attributes_secondary) {
		this.attributes_secondary = attributes_secondary;
	}

	public boolean getCoolDown() {
		return coolDown;
	}

	public void setCoolDown(boolean coolDown) {
		this.coolDown = coolDown;
	}

	public boolean getDuration() {
		return duration;
	}

	public void setDuration(boolean duration) {
		this.duration = duration;
	}

	public void setModel_price_tokens(Long model_price_tokens) {
		this.model_price_tokens = model_price_tokens;
	}
	public Long getModel_price_tokens() {
		return model_price_tokens;
	}

	public void setModel_price_gold(BigDecimal model_price_gold) {
		this.model_price_gold = model_price_gold;
	}
	public BigDecimal getModel_price_gold() {
		return model_price_gold;
	}

	public void setItem_config(String item_config) {
		this.item_config = item_config;
	}
	public String getItem_config() {
		return item_config;
	}
	public BigDecimal getPrice() {return price;}
	public void setPrice(BigDecimal price) {this.price = price;}
	public BigDecimal getPriceTokens() {return priceTokens;}
	public void setPriceTokens(BigDecimal priceTokens) {this.priceTokens = priceTokens;}

	public String getModel_icon() {
		return model_icon;
	}

	public void setModel_icon(String model_icon) {
		this.model_icon = model_icon;
	}
}