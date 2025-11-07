package com.smallworlds;

import com.smallworlds.service.result.ServiceResult;
import org.red5.logging.Red5LoggerFactory;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IClient;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.event.IEvent;
import org.red5.server.api.scope.IBasicScope;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.service.IServiceCall;
import org.red5.server.api.service.IServiceCapableConnection;
import org.slf4j.Logger;
import org.springframework.context.ApplicationContext;
  

public class ControlHandler extends MultiThreadedApplicationAdapter {

	private static Logger log = Red5LoggerFactory.getLogger(ControlHandler.class);

	private IScope scope;
	IConnection conn = Red5.getConnectionLocal();
	IServiceCapableConnection invokeConn = (IServiceCapableConnection) conn;

	@SuppressWarnings("unused")
	private ApplicationContext context;

	public ServiceResult controllerSetProperty(Object[] params) {
		log.info("controllerSetProperty - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult controlledSetProperty(Object[] params) {
		log.info("controlledSetProperty - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult removeControlled(Object[] params) {
		log.info("removeControlled - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult controlledSend(Object[] params) {
		log.info("controlledSend - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult controllerSend(Object[] params) {
		log.info("controllerSend - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult registerControlled(Object[] params) {
		log.info("registerControlled - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult registerController(Object[] params) {
		log.info("registerController - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult discardRequests(Object[] params) {
		log.info("discardRequests - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult getControllerSharedObject(Object[] params) {
		log.info("getControllerSharedObject - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}
	public ServiceResult unregisterController(Object[] params) {
		log.info("unregisterController - params: {} ", new Object[]{ params});
		return new ServiceResult();
	}

//	public boolean say(Object[] params)
//	{
//		log.info("chat - params: {} ", new Object[]{ params});
//
//		Object uid = params[1];
//		Object text = params[2];
//	    Date now = new Date();
//		ObjectMap<Object, Object> req = new ObjectMap<>();
//		req.put("time", now);
//		req.put("text", text);
//		req.put("toId", null);
//		req.put("senderId", uid);
////		req.put("whisperToId", null);
////		req.put("unfilteredText", text);
//		req.put("type", "says");
//		Object[] result;
//		result = new Object[] {req};
//		//TODO Make sure this sent to everyone in the same scope
//		invokeConn.invoke("onChat", result);
////		invokeConn.notifyAll();
//
//
//		return true;
//
//	}
	@Override
	public boolean handleEvent(IEvent arg0) {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public boolean addChildScope(IBasicScope arg0) {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public boolean connect(IConnection arg0, IScope arg1, Object[] arg2) {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public void disconnect(IConnection arg0, IScope arg1) {
		// TODO Auto-generated method stub
		
	}
	@Override
	public boolean join(IClient arg0, IScope arg1) {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public void leave(IClient arg0, IScope arg1) {
		// TODO Auto-generated method stub
		
	}
	@Override
	public void removeChildScope(IBasicScope arg0) {
		// TODO Auto-generated method stub
		
	}
	@Override
	public boolean serviceCall(IConnection arg0, IServiceCall arg1) {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public boolean start(IScope arg0) {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public void stop(IScope arg0) {
		// TODO Auto-generated method stub
		
	}
	
	
}
