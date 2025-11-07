package com.smallworlds.service.user;

import com.smallworlds.SwmsCore;
import com.smallworlds.service.result.RecordSetResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.service.result.StringResult;
import org.red5.io.utils.ObjectMap;
import org.red5.server.api.IClient;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.event.IEvent;
import org.red5.server.api.scope.IBasicScope;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.scope.IScopeHandler;
import org.red5.server.api.service.IServiceCall;
import org.red5.server.net.rtmp.RTMPMinaConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

public class user implements IScopeHandler {
    private static final Logger log = LoggerFactory.getLogger(user.class);

    public RecordSetResult setRecordSetResult(ArrayList<Object> params)
    {
        RecordSetResult result = new RecordSetResult();
//        result.setRecordSet(params);
        return result;
    }

    public StringResult getAbuseReportManagers()
    {
        return new StringResult("eNpztDXQUXAGEQEgwh1EuIKIUBDhCyKCbQ0Al7gH0g==");
    }

    public ServiceResult getEscalators()
    {
        return new ServiceResult();
    }

    public ServiceResult getInfractors()
    {
        return new ServiceResult();
    }
    public ServiceResult getSecretQuestions()
    {
        return new ServiceResult();
    }

    public RecordSetResult getOnlineStaff()
    {
        ArrayList<Object> params = new ArrayList<Object>();
//        return setRecordSetResult(params);
        return null;
    }
    public RecordSetResult searchUsers(Object[] params)
    {
        log.info("searchUsers - params: {} ",new Object[] {params});
        Object timeconfig = params[0], userId = params[1], param2 = params[2], param3 = params[3], param4 = params[4], avatarId = params[5],
                firstName = params[6], lastName = params[7], nameInstance = params[8], param5 = params[9], exact = params[10], online = params[11];
        ObjectMap<Object,Object> result = new ObjectMap<>();
        ObjectMap<Object,Object> user = new ObjectMap<>();
        ObjectMap<Object,Object> defaultAvatar = new ObjectMap<>();
        user.put("id", userId);

        result.put("id", userId);
        result.put("user", user);
        ArrayList<Object> avatars = new ArrayList<>();
        avatars.add(result);
        IConnection conn = Red5.getConnectionLocal();
        //invoke
//        IServiceCapableConnection sc = (IServiceCapableConnection) conn;
//        sc.invoke("updateAccountBalances");
        return new RecordSetResult(avatars);
    }

    public ServiceResult bootUser(Object[] params) {
        log.info("bootUser - params: {} ", new Object[]{params});
        Object timeconfig = params[0], userId = params[1];
//        IConnection conn = Red5.getConnectionLocal();
//        ServiceResult result = new ServiceResult();
//        result.put("success", true);
//        Object data = new Object[]{String.valueOf(userId), "Madison", "SmallWorlds", "Mod"};
//        AvatarsDaoImpl avatarboot = new AvatarsDaoImpl();
//        Avatars Aviboot = avatarboot.getAvatarInfo(Integer.parseInt(String.valueOf(userId)));
//        result.setSuccess(true);
//        SwmsCore core = (SwmsCore) conn.getScope().getContext().getBean("web.handler");
//                core.boot(userId);
//        if (conn instanceof IServiceCapableConnection invokeConn)
//        {
//            invokeConn.invoke("boot", new Object[]{String.valueOf(userId), "Madison", "SmallWorlds", "Mod"});
//        }
        Red5.setConnectionLocal((RTMPMinaConnection)SwmsCore.iConnection);
//        invokeOnAllConnections("boot", new Object[]{Aviboot.getAvatar_id(), Aviboot.getFirstName(), Aviboot.getLastName(), "Mod"});
        SwmsCore.SMIBoot(String.valueOf(userId), SwmsCore.roomScope, SwmsCore.iConnection);
//        IServiceCapableConnection invokeConn = (IServiceCapableConnection) SwmsCore.iConnection;
//        invokeConn.invoke("boot", new Object[]{String.valueOf(userId), "Madison", "SmallWorlds", "Mod"});

        return new ServiceResult();

//            SwmsCore.getInstance().bootUser(userId);
    }

    @Override
    public boolean start(IScope scope) {
        log.info("start - scope: {} ", new Object[]{scope});
        return false;
    }

    @Override
    public void stop(IScope scope) {
        log.info("stop - scope: {} ", new Object[]{scope});
    }

    @Override
    public boolean connect(IConnection conn, IScope scope, Object[] params) {
        log.info("connect - params: {} ", new Object[]{params});
        return false;
    }

    @Override
    public void disconnect(IConnection conn, IScope scope) {

    }

    @Override
    public boolean addChildScope(IBasicScope scope) {
        return false;
    }

    @Override
    public void removeChildScope(IBasicScope scope) {

    }

    @Override
    public boolean join(IClient client, IScope scope) {
        log.info("join - client: {} ", new Object[]{client});
        return false;
    }

    @Override
    public void leave(IClient client, IScope scope) {

    }

    @Override
    public boolean serviceCall(IConnection conn, IServiceCall call) {
        log.info("serviceCall - params: {} ", new Object[]{call.getServiceName()});
        return false;
    }

    @Override
    public boolean handleEvent(IEvent event) {
        log.info("handleEvent - params: {} ", new Object[]{event.getType()});
        return false;
    }
}
