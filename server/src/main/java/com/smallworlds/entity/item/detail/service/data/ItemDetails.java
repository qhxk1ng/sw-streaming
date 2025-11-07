package com.smallworlds.entity.item.detail.service.data;

import com.smallworlds.entity.item.core.dao.data.Item;
import com.smallworlds.entity.item.model.Model;

public class ItemDetails {
    public Model model;
    public Item item;
    public String giftWrapModelIcon;
    public String giftedByAvatarFName;
    public String giftWrapModelSource;
    public String giftedByAvatarLName;
    public String giftedByAvatarThumbPostfix;

    public ItemDetails() {
        super();

        this.giftWrapModelIcon = "";
        this.giftedByAvatarFName = "";
        this.giftWrapModelSource = "";
        this.giftedByAvatarLName = "";
        this.giftedByAvatarThumbPostfix = "";
    }

    public ItemDetails(Model model, String itemSpace, Item item, String giftWrapModelIcon, String giftedByAvatarFName, String giftWrapModelSource, String giftedByAvatarLName, String giftedByAvatarThumbPostfix) {
        this.model = model;
        this.item = item;
        this.giftWrapModelIcon = giftWrapModelIcon;
        this.giftedByAvatarFName = giftedByAvatarFName;
        this.giftWrapModelSource = giftWrapModelSource;
        this.giftedByAvatarLName = giftedByAvatarLName;
        this.giftedByAvatarThumbPostfix = giftedByAvatarThumbPostfix;
    }

//    public ItemDetails(ArrayList<Model> model, ArrayList<Item> item) {
//        this.model = model;
//        this.item = item;
//    }

    public ItemDetails(boolean add, boolean add1) {

    }

    public ItemDetails(Model model, Item item) {
        this.model = model;
        this.item = item;
    }
}
