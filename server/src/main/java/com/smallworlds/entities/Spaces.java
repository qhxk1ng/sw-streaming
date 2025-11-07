package com.smallworlds.entities;

public class Spaces {
	// avatar_spaces
	private long id;
	private String avatar_id;
	private int user_id;
	private int modelId;
	private String name;
	private String desc;
	private String accessControl;
	private String config;
	private int maxVisitors;
	private boolean instanceable;
	private String forSale;
	private int salePriceTokens;
	private int salePriceGold;
	private String alias;
	private String window_widget_config;
	private boolean showInPlacePanel;

	private Number lastPurchasedAmount;
	private Number lastPurchasedTokens;
	private String spaceSnapShotSource;
	private String spaceThumbnailSource;



	private String type;
	private String icon;

	//space_models
	private int model_id;
	private String model_cid;
	private String model_icon;
	private String model_tags;
	private String model_xplevelscript_id;
	private String model_details;
	private String model_default_edit_control;
	private String model_category;
	private String model_source;
	private String model_default_access_control;
	private String model_desc;
	private String model_game_id;
	private String model_premium_only;
	private String model_type;
	private String model_xpleveltype_id;
	private String model_default_move_control;
	private String model_xml;
	private int model_price_tokens;
	private int model_allowed_count;
	private int model_price;
	private int model_min_xplevel;

	public Spaces()
	{
		
	}
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getAvatar_id() {
		return avatar_id;
	}
	public void setAvatar_id(String avatar_id) {
		this.avatar_id = avatar_id;
	}
	public int getModelId() {
		return modelId;
	}
	public void setModelId(int modelId) {
		this.modelId = modelId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDesc() {
		return desc;
	}
	public void setDesc(String desc) {
		this.desc = desc;
	}
	public String getAccessControl() {
		return accessControl;
	}
	public void setAccessControl(String accessControl) {
		this.accessControl = accessControl;
	}
	public String getConfig() {
		return config;
	}
	public void setConfig(String config) {
		this.config = config;
	}
	public int getMaxVisitors() {
		return maxVisitors;
	}
	public void setMaxVisitors(int maxVisitors) {
		this.maxVisitors = maxVisitors;
	}
	public boolean isInstanceable() {
		return instanceable;
	}
	public void setInstanceable(boolean instanceable) {
		this.instanceable = instanceable;
	}

	public String getForSale() {
		return forSale;
	}
	public void setForSale(String forSale) {
		this.forSale = forSale;
	}
	public int getSalePriceTokens() {
		return salePriceTokens;
	}
	public void setSalePriceTokens(int salePriceTokens) {
		this.salePriceTokens = salePriceTokens;
	}
	public int getSalePriceGold() {
		return salePriceGold;
	}
	public void setSalePriceGold(int salePriceGold) {
		this.salePriceGold = salePriceGold;
	}
	public String getAlias() {
		return alias;
	}
	public void setAlias(String alias) {
		this.alias = alias;
	}
	public String getWindow_widget_config() {
		return window_widget_config;
	}
	public void setWindow_widget_config(String window_widget_config) {
		this.window_widget_config = window_widget_config;
	}
	public int getModel_id() {
		return model_id;
	}
	public void setModel_id(int model_id) {
		this.model_id = model_id;
	}
	public String getModel_cid() {
		return model_cid;
	}
	public void setModel_cid(String model_cid) {
		this.model_cid = model_cid;
	}
	public String getModel_icon() {
		return model_icon;
	}
	public void setModel_icon(String model_icon) {
		this.model_icon = model_icon;
	}
	public String getModel_tags() {
		return model_tags;
	}
	public void setModel_tags(String model_tags) {
		this.model_tags = model_tags;
	}
	public String getModel_xplevelscript_id() {
		return model_xplevelscript_id;
	}
	public void setModel_xplevelscript_id(String model_xplevelscript_id) {
		this.model_xplevelscript_id = model_xplevelscript_id;
	}
	public String getModel_details() {
		return model_details;
	}
	public void setModel_details(String model_details) {
		this.model_details = model_details;
	}
	public String getModel_default_edit_control() {
		return model_default_edit_control;
	}
	public void setModel_default_edit_control(String model_default_edit_control) {
		this.model_default_edit_control = model_default_edit_control;
	}
	public String getModel_category() {
		return model_category;
	}
	public void setModel_category(String model_category) {
		this.model_category = model_category;
	}
	public String getModel_source() {
		return model_source;
	}
	public void setModel_source(String model_source) {
		this.model_source = model_source;
	}
	public String getModel_default_access_control() {
		return model_default_access_control;
	}
	public void setModel_default_access_control(String model_default_access_control) {
		this.model_default_access_control = model_default_access_control;
	}
	public String getModel_desc() {
		return model_desc;
	}
	public void setModel_desc(String model_desc) {
		this.model_desc = model_desc;
	}
	public String getModel_game_id() {
		return model_game_id;
	}
	public void setModel_game_id(String model_game_id) {
		this.model_game_id = model_game_id;
	}
	public String getModel_premium_only() {
		return model_premium_only;
	}
	public void setModel_premium_only(String model_premium_only) {
		this.model_premium_only = model_premium_only;
	}
	public String getModel_type() {
		return model_type;
	}
	public void setModel_type(String model_type) {
		this.model_type = model_type;
	}
	public String getModel_xpleveltype_id() {
		return model_xpleveltype_id;
	}
	public void setModel_xpleveltype_id(String model_xpleveltype_id) {
		this.model_xpleveltype_id = model_xpleveltype_id;
	}
	public String getModel_default_move_control() {
		return model_default_move_control;
	}
	public void setModel_default_move_control(String model_default_move_control) {
		this.model_default_move_control = model_default_move_control;
	}
	public String getModel_xml() {
		return model_xml;
	}
	public void setModel_xml(String model_xml) {
		this.model_xml = model_xml;
	}
	public int getModel_price_tokens() {
		return model_price_tokens;
	}
	public void setModel_price_tokens(int model_price_tokens) {
		this.model_price_tokens = model_price_tokens;
	}
	public int getModel_allowed_count() {
		return model_allowed_count;
	}
	public void setModel_allowed_count(int model_allowed_count) {
		this.model_allowed_count = model_allowed_count;
	}
	public int getModel_price() {
		return model_price;
	}

	public boolean isShowInPlacePanel() {
		return showInPlacePanel;
	}

	public void setShowInPlacePanel(boolean showInPlacePanel) {
		this.showInPlacePanel = showInPlacePanel;
	}

	public Number getLastPurchasedAmount() {
		return lastPurchasedAmount;
	}

	public void setLastPurchasedAmount(Number lastPurchasedAmount) {
		this.lastPurchasedAmount = lastPurchasedAmount;
	}

	public Number getLastPurchasedTokens() {
		return lastPurchasedTokens;
	}

	public void setLastPurchasedTokens(Number lastPurchasedTokens) {
		this.lastPurchasedTokens = lastPurchasedTokens;
	}

	public void setModel_price(int model_price) {
		this.model_price = model_price;
	}
	public int getModel_min_xplevel() {
		return model_min_xplevel;
	}
	public void setModel_min_xplevel(int model_min_xplevel) {
		this.model_min_xplevel = model_min_xplevel;
	}
	public void setOwner_id(int owner_id) {
		this.user_id = owner_id;
	}
	public int getOwner_id() {
		return user_id;
	}
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}
	public String getSpaceSnapShotSource() {
		return spaceSnapShotSource;
	}

	public void setSpaceSnapShotSource(String spaceSnapShotSource) {
		this.spaceSnapShotSource = spaceSnapShotSource;
	}

	public String getSpaceThumbnailSource() {
		return spaceThumbnailSource;
	}

	public void setSpaceThumbnailSource(String spaceThumbnailSource) {
		this.spaceThumbnailSource = spaceThumbnailSource;
	}

	public String getIcon() {
		return icon;
	}

	public void setIcon(String icon) {
		this.icon = icon;
	}
}
