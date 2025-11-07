package com.smallworlds;

import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IAttributeStore;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.so.ISharedObject;
import org.red5.server.api.so.ISharedObjectBase;
import org.red5.server.api.so.ISharedObjectListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class soListener extends MultiThreadedApplicationAdapter implements ISharedObjectListener {
	private static Logger log = LoggerFactory.getLogger(soListener.class);
	private IScope roomScope;
	public int userId = 0;
	ISharedObject itemData = null;
	boolean firstLoad;

	public soListener() {
	}

	public soListener(IScope roomScope) {
		this.roomScope = roomScope;
	}


	public soListener(IScope roomScope, int userId) {
		this.roomScope = roomScope;
		this.userId = userId;
	}

	public soListener(IScope roomScope, Object firstLoad) {
		this.roomScope = roomScope;
		this.firstLoad = (boolean) firstLoad;
	}

	@Override
	public void onSharedObjectClear(ISharedObjectBase so) {
		log.info("Shared object cleared");

	}

	@Override
	public void onSharedObjectConnect(ISharedObjectBase so) {
		log.info("Client connected to the shared object {}", so.toString());

	}

	@Override
	public void onSharedObjectDelete(ISharedObjectBase so, String key) {
		log.info("Property {} deleted from shared object", key);

	}

	@Override
	public void onSharedObjectDisconnect(ISharedObjectBase so) {
		log.info("Client disconnected from the shared object {}", so.toString());

		IConnection conn = Red5.getConnectionLocal();
//		ISharedObject avis = getSharedObject(roomScope,"Avatars");
//		String avi = "Avatars";
//		if (so.toString().contains(avi))
//			{
//				Set<IConnection> connections = roomScope.getClientConnections();
//				for(IConnection connection : connections){			
//					if(connection.isConnected()){		
//						so.removeAttribute(String.valueOf(userId));
//					}			       
//
//				} 
//				
//			}		
	}

	@Override
	public void onSharedObjectSend(ISharedObjectBase so, String method, List<?> params) {
		log.info("Shared Object send called for method {}", method);

	}

	@Override
	public void onSharedObjectUpdate(ISharedObjectBase so, IAttributeStore values) {
		log.info("Shared object attribute store is updated");

	}

	@Override
	public void onSharedObjectUpdate(ISharedObjectBase so, Map<String, Object> map) {
		log.info("Shared object multiple properties are updated");
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			log.info(entry.getKey() + "/" + entry.getValue());
		}
	}

	@Override
	public void onSharedObjectUpdate(ISharedObjectBase so, String key, Object value) {
		log.info("Shared object {} property {} is updated to {}", so.toString(), key, value);
//		int total = 0;
//		if (roomScope == null) {
//			roomScope = Red5.getConnectionLocal().getScope();
//		}
//		Set<IConnection> connections = roomScope.getClientConnections();
//		for(IConnection connection : connections){
//			if(connection.isConnected()){
//				total++;
//			}
//		}
		if (so.toString().contains("Item.")) {
//			Map<String, Double> pos = (Map<String, Double>) value;
////			pos.put("x", pos.get("x"));
//
////			so.setAttribute("pos", pos);
////			boolean di = ((Boolean) firstLoad).booleanValue();
//			if (!firstLoad)
//			{
//			if (so.getAttribute("uid") != null) {
				String itemDat = so.toString().substring(so.toString().indexOf("Item."), so.toString().indexOf(" version"));
				String itemId = itemDat.replace("Item.", "");
				ISharedObject ItemsSO = getSharedObject(roomScope, "Items");
				ItemsSO.setDirty(itemId);
				itemData = getSharedObject(roomScope, itemDat);
//			if (Objects.equals(key, "angle")) {
//				IConnection conn = Red5.getConnectionLocal();
//				IServiceCapableConnection invokeConn = (IServiceCapableConnection) conn;
//				invokeConn.invoke(key, new Object[] {value});
					log.info("Stats: {}",itemData.getStatistics().getActiveListeners());
////				itemData.sendMessage(key, List.of(value));
//			}
//				itemData.setDirty(key);
//			}
		}

//				itemData = getSharedObject(roomScope, itemDat);
////				itemData.release();
////				itemData.clear();
//				String itemId = itemDat.replace("Item.", "");
//				ItemsDaoImpl itemDao = new ItemsDaoImpl();
//				itemDao.updateItems(key, value, itemId);
////				itemDao.getItemFromID(roomScope, itemId);
//
//			}
//			firstLoad = false;
//
//		}

//		if (total > 1 && so.getAttribute("item") != null) {
//		}
//		if (so.hasAttribute("item")) {
//			String itemDat = so.toString().substring(so.toString().indexOf("Item."), so.toString().indexOf(" version"));
////			String itemId = itemDat.replace("Item.", "");
////			itemData.setDirty(key);
////			ItemsDaoImpl itemDao = new ItemsDaoImpl();
////				itemDao.updateItems(key, value, itemId);
////			Set<IConnection> connections = roomScope.getClientConnections();
////			for(IConnection connection : connections){
////				if(connection.isConnected()){
////					itemData.acquire();
//			so.setAttribute(key, value);
////					so.setDirty(true);
////					itemData.release();
//			so.notify();
////					}
//
////			}
//
//		}
	}
}
