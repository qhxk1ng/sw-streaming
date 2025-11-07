package com.smallworlds.listeners;

import com.smallworlds.daoimpl.ItemsDaoImpl;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IAttributeStore;
import org.red5.server.api.Red5;
import org.red5.server.api.so.ISharedObject;
import org.red5.server.api.so.ISharedObjectBase;
import org.red5.server.api.so.ISharedObjectListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class itemListener extends MultiThreadedApplicationAdapter implements ISharedObjectListener {
    private static Logger log = LoggerFactory.getLogger(itemListener.class);
    boolean firstLoad = false;
    static String key;
    static Object value;
    public String itemID;
    public itemListener(String item_id) {
        this.itemID = item_id;
    }

    @Override
    public void onSharedObjectConnect(ISharedObjectBase iSharedObjectBase) {
//        log.info("onSharedObjectConnect {}" ,iSharedObjectBase.toString());
    }

    @Override
    public void onSharedObjectDisconnect(ISharedObjectBase iSharedObjectBase) {

    }


    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, String s, Object o) {
//        so.beginUpdate();
//
        if (!Objects.equals(s, "resetTime")) {
//        log.info("Shared object {} property {} is updated to {} ", so.toString(), s, o);
        String itemDat = so.toString().substring(so.toString().indexOf("Item."), so.toString().indexOf(" version"));
            String itemId = itemDat.replace("Item.", "");
				ItemsDaoImpl itemDao = new ItemsDaoImpl();
//				invokeConn.invoke(key, new Object[] {value});
//        log.info("Stats: {}",itemData.getStatistics().getActiveListeners());
////				itemData.sendMessage(key, List.of(value));
//			}
//				itemData.setDirty(key);
//			}
//    }

//            itemController.setDirty(itemID);
//            itemController.acquire();
//            itemController.setAttribute("waken", itemId);
//            itemController.setDirty("waken");
    ISharedObject item = getSharedObject(Red5.getConnectionLocal().getScope(), itemDat);
//    if (Objects.equals(s, "pos") || Objects.equals(s, "angle") || Objects.equals(s, "gridActive")
//        || Objects.equals(s, "parentItemId") || Objects.equals(s, "gateState")
//            || Objects.equals(s, "animation") || Objects.equals(s, "interactable"))
            itemDao.updateItems(s, o, itemID);
            if (!item.hasAttribute("dirty")) {
                if (!item.isAcquired())
                    item.acquire();

                if (item.isAcquired()) {
                    item.setAttribute("dirty", true);
                    item.release();
                }
            }
//                item.release();
//            }
//            ISharedObject itemController = getSharedObject(Red5.getConnectionLocal().getScope(), "Items.Controller");
//
//            if (!itemController.isAcquired())
//                itemController.acquire();
//            itemController.sendMessage("waken", List.of(new Object[]{itemId}));
//            if (itemController.isAcquired())
//                itemController.release();


        }
//        if (firstLoad)
//            firstLoad = false;
////        if (Objects.equals(s, "pos") && !firstLoad)
////        {
////            so.setAttribute(s,o);
////
////        }
//        if (so.toString().contains("Item.")) {
////            String itemDat = so.toString().substring(so.toString().indexOf("Item."), so.toString().indexOf(" version"));
////            String itemId = itemDat.replace("Item.", "");
////            IScope roomScope = Red5.getConnectionLocal().getScope();
////            ISharedObject ItemsSO = getSharedObject(roomScope, "Items.Controller");
////            ItemsSO.setAttribute("waken", itemId);
////            ItemsSO.setDirty("waken");
////            ISharedObject itemData = getSharedObject(roomScope, itemDat);
//        }
//        so.endUpdate();
    }

//    private void setData(String s, Object o, String itemId)
//    {
//        key = s;
//        value = o;
//        itemID = itemId;
//    }
//    public static String getKey()
//    {
//        return key;
//    }
//    public static Object getValue()
//    {
//        return value;
//    }
//    public static String getItemID()
//    {return itemID;}

    @Override
    public void onSharedObjectUpdate(ISharedObjectBase iSharedObjectBase, IAttributeStore iAttributeStore) {
//    log.info("onSharedObjectUpdate");
    }

    @Override
    public void onSharedObjectUpdate(ISharedObjectBase iSharedObjectBase, Map<String, Object> map) {
//    log.info("onSharedObjectUpdate");
    }

    @Override
    public void onSharedObjectDelete(ISharedObjectBase iSharedObjectBase, String s) {
    log.info("onSharedObjectDelete");
    }

    @Override
    public void onSharedObjectClear(ISharedObjectBase iSharedObjectBase) {
    log.info("onSharedObjectClear");
    }

    @Override
    public void onSharedObjectSend(ISharedObjectBase iSharedObjectBase, String s, List<?> list) {
        log.info("onSharedObjectSend {}{}", s , list);
    }
}
