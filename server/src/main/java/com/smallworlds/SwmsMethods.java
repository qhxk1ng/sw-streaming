package com.smallworlds;

import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IConnection;

import org.red5.server.api.Red5;

import java.time.format.DateTimeFormatter;  
import java.time.LocalDateTime;    

public class SwmsMethods extends MultiThreadedApplicationAdapter
{
	public void getClientId(Object[] params)
	{
		log.info("getClientId - params: {} ", new Object[]{ params});
		IConnection conn = Red5.getConnectionLocal();
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	    LocalDateTime now = LocalDateTime.now();  
		conn.setAttribute("serverTime", dtf.format(now));
		conn.setAttribute("success", true);
		conn.setAttribute("clientId", conn.getClient().getId());

	}
}
