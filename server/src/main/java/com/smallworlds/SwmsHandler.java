package com.smallworlds;

import org.red5.logging.Red5LoggerFactory;
import org.red5.server.api.IClient;
import org.red5.server.api.IConnection;
import org.red5.server.api.event.IEvent;
import org.red5.server.api.scope.IBasicScope;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.scope.IScopeHandler;
import org.red5.server.api.service.IServiceCall;
import org.red5.server.scope.Scope;
import org.slf4j.Logger;
import org.springframework.context.ApplicationContext;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.time.LocalDateTime;    
/**
 * Primary "oflaDemo" class, it handles all the features and functions of a standard red5 application. This code is based on original code in the
 * oflaDemo application.
 * 
 * @author Paul Gregoire
 */
public class SwmsHandler implements IScopeHandler {

	private static Logger log = Red5LoggerFactory.getLogger(SwmsHandler.class);

	private IScope scope;
	
	@SuppressWarnings("unused")
	private ApplicationContext context;

	public boolean start(IScope scope) {
		log.info("start: {}", scope);
		return true;
	}

	public void stop(IScope scope) {
		log.info("stop: {}", scope);
		if (scope != null) {
			//un-initializing admin scope and children
			((Scope) this.scope).uninit();
		}
	}

	public boolean handleEvent(IEvent event) {
		log.debug("Scope event: {}", event);
		return false;
	}		
			
	public boolean connect(IConnection conn, IScope scope, Object[] params) {
		log.info("connect - conn: {} params: {} scope: {}", new Object[]{conn, params, scope});
		return true;
	}
	
	public static Map<String, Object> getClientId(IConnection conn, Object[] params)
	{
		log.info("getClientId - params: {} ", new Object[]{ conn.getAttributes()});
//		IConnection conn = Red5.getConnectionLocal();
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	    LocalDateTime now = LocalDateTime.now();  
		conn.setAttribute("serverTime", dtf.format(now));
		conn.setAttribute("success", true);
		conn.setAttribute("clientId", conn.getClient().getId());
		log.info("hi ",new Object[] { conn.getAttributes()});
		return conn.getAttributes();

	}

	public void disconnect(IConnection conn, IScope scope) {
		log.info("disconnect");
		// Get the previously stored username
		String rid = conn.getClient().getId();
		// Unregister user
		log.info("Client with id {} disconnected.", rid);
		
	}

	public boolean join(IClient client, IScope scope) {
		log.info("join - client: {} scope: {}", new Object[]{client, scope});
		return true;
	}

	public void leave(IClient client, IScope scope) {		
		log.info("leave");
	}

	public boolean addChildScope(IBasicScope scope) {
		log.info("addChildScope: {}", scope);
		return false;
	}

	public void removeChildScope(IBasicScope scope) {
		log.info("removeChildScope: {}", scope);
	}

	public boolean serviceCall(IConnection conn, IServiceCall call) {
		log.info("serviceCall {}", call);
		return true;
	}

	public void setContext(ApplicationContext ctx) {
		this.context = ctx;
	}

	/**
	 * @param scope the scope to set
	 */
	public void setScope(IScope scope) {
		this.scope = scope;
	}
	
}
