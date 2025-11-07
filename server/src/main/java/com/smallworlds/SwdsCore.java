package com.smallworlds;

import org.red5.logging.Red5LoggerFactory;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IClient;
import org.red5.server.api.IClientRegistry;
import org.red5.server.api.IConnection;
import org.red5.server.api.scope.IScope;
import org.slf4j.Logger;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

public class SwdsCore extends MultiThreadedApplicationAdapter implements ApplicationContextAware {
    private static final Logger log = Red5LoggerFactory.getLogger(SwdsCore.class);
    private static ApplicationContext applicationContext;
    private IClientRegistry clientRegistry;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        log.info("Setting application context");
        SwdsCore.applicationContext = applicationContext;
    }

    public static <T> T getBean(Class<T> beanClass) {
        return applicationContext.getBean(beanClass);
    }

    @Override
    public boolean appStart(IScope scope) {
        log.info("Application starting");
        // Get a reference to the client registry
        clientRegistry = scope.getContext().getClientRegistry();
        return super.appStart(scope);
    }

    @Override
    public void appStop(IScope scope) {
        log.info("Application stopping");
        super.appStop(scope);
    }

    @Override
    public void disconnect(IConnection conn, IScope scope) {
        log.info("Client disconnecting: {}", conn.getClient().getId());
        // Safely remove the client
        if (conn != null && conn.getClient() != null) {
            safelyRemoveClient(conn.getClient());
        }
        super.disconnect(conn, scope);
    }

    private void safelyRemoveClient(IClient client) {
        if (clientRegistry != null && client != null) {
            synchronized (clientRegistry) {
                try {
                    String clientId = client.getId();
                    if (clientRegistry.hasClient(clientId)) {
                        log.info("Removing client: {}", clientId);
                        clientRegistry.lookupClient(clientId).disconnect();
                    }
                } catch (Exception e) {
                    log.error("Error removing client from registry", e);
                }
            }
        }
    }
}