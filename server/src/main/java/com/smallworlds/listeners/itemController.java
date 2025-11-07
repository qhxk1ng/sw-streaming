package com.smallworlds.listeners;

import org.red5.io.utils.ObjectMap;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IAttributeStore;
import org.red5.server.api.Red5;
import org.red5.server.api.so.ISharedObject;
import org.red5.server.api.so.ISharedObjectBase;
import org.red5.server.api.so.ISharedObjectListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class itemController extends MultiThreadedApplicationAdapter implements ISharedObjectListener
{
    private static Logger log = LoggerFactory.getLogger(itemController.class);

    @Override
    public void onSharedObjectConnect(ISharedObjectBase so) {
        log.info("onSharedObjectConnect {} ", so);
    }

    @Override
    public void onSharedObjectDisconnect(ISharedObjectBase so) {
        log.info("onSharedObjectDisconnect {}", so);
    }

    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, String key, Object value) {
//        log.info("onSharedObjectUpdate {} {}", key, value);
//        String itemDat = so.toString().substring(so.toString().indexOf("waken"));
    }

    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, IAttributeStore values) {
        log.info("onSharedObjectUpdate {}", values);
    }

    @Override
    public void onSharedObjectUpdate(ISharedObjectBase so, Map<String, Object> values) {
//        log.info("onSharedObjectUpdate {}", values);
    }

    @Override
    public void onSharedObjectDelete(ISharedObjectBase so, String key) {
        log.info("onSharedObjectDelete {} {}", key, so);
    }

    @Override
    public void onSharedObjectClear(ISharedObjectBase so) {
        log.info("onSharedObjectClear");
    }

    @Override
    public void onSharedObjectSend(ISharedObjectBase so, String method, List<?> params) {
//        log.info("onSharedObjectSend {}{}", method , params);
        if (method.equals("waken")) {
            so.setAttribute("waken", params.get(0));
            String itemId = params.get(0).toString();
            ISharedObject itemsC = getSharedObject(Red5.getConnectionLocal().getScope(), "Items.Controller");
//            if (itemsC.hasAttribute("waken")) {
//                itemsC.setDirty("waken");
//                itemsC.removeAttribute("waken");
//            }
            itemsC.setAttribute("waken", itemId);
            itemsC.setDirty("waken");
        }

        if (method.equals("routeExecute")) {
            //TODO FIX ASYNC ERROR?
            // params = [{0=c03d6998aa9b5dbd3515, 1=onSay, 2=hi}] get the first param and second param
            //list is an objectMap
            ObjectMap<Object, Object> map = (ObjectMap<Object, Object>) params.get(0);
            log.debug("Route execute map: {}", map.toString());
            String itemId = map.get(0).toString();
            String methodName = map.get(1).toString();
            // could be null
            assert map.get(2) != null;
            String text = map.get(2).toString();

            // {0=c03d6998aa9b5dbd3515, 1=onSay, 2=hi}
            // get the value of the first param


            log.debug("Processing item - itemId: {}, methodName: {}, text: {}", itemId, methodName, text);
            ISharedObject itemsC = getSharedObject(Red5.getConnectionLocal().getScope(), "Items.Controller");
            ISharedObject items = getSharedObject(Red5.getConnectionLocal().getScope(), "Items");
            ISharedObject item = getSharedObject(Red5.getConnectionLocal().getScope(),"Item." + itemId);
            // do async shared object update

            if (!item.isAcquired() || !items.isAcquired() || !itemsC.isAcquired()) {
                item.acquire();
                items.acquire();
                itemsC.acquire();
            }
//                try {
//                    Thread.sleep(5000);
            items.setDirty(itemId);
            itemsC.sendMessage("waken", List.of(new Object[]{itemId}));
//            item.sendMessage("waken", List.of(itemId));

            // wait 3 seconds for item to wake up
            new java.util.Timer(true).schedule(
                    new java.util.TimerTask() {
                        @Override
                        public void run() {
                            item.sendMessage( methodName, List.of(text));
                            item.setDirty(true);
                            if (itemsC.isAcquired() || items.isAcquired() || item.isAcquired()) {
                                itemsC.release();
                                items.release();
                                item.release();
                            }

                        }
                    },
                    100);

                    // then send the message to the item


            // set the item to dirty

//            this.addScheduledJob(100, new IScheduledJob() {
//                @Override
//                public void execute(ISchedulingService jobs0) {
//                    iconn.invoke("receiveVariable", new Object[] { sendList.toArray() });
//                    sendList.clear();

//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }

//            }
//            });

//            if (!item.isAcquired())
//                item.acquire();
//            if (!items.isAcquired())
//                items.acquire();
//            Thread t = new Thread(() -> {
//                try {
//                    itemsC.wait(1000);
//                    item.wait(1000);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }


//            if (!itemsC.isAcquired())
//                itemsC.acquire();

                Timestamp timestamp = new Timestamp(System.currentTimeMillis());
                Date date = new Date();
//            item.beginUpdate();
//            item.removeAttribute("resetTime");
//            item.setAttribute("resetTime", timestamp);
////            item.endUpdate();
//            item.setDirty("resetTime");
//            itemsC.removeAttribute("waken");
//            itemsC.setDirty("waken");
//            itemsC.setAttribute("waken", itemId);
//            itemsC.setDirty("waken");


//            new java.util.Timer().schedule(
//
//                    new java.util.TimerTask() {
//                        @Override
//                        public void run() {
//
//                            try {
//                                item.removeAttribute("resetTime");
//                                item.setAttribute("resetTime", 0);
//                                item.setDirty("resetTime");
//                                items.setDirty(itemId);
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }
//        },
//        2000
//		);


//            item.release();
//            items.release();

//            });
//            t.start();

        }
    }
}
