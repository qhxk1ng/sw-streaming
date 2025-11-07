package com.smallworlds.websocket;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.red5.net.websocket.WSConstants;
import org.red5.net.websocket.WebSocketConnection;
import org.red5.net.websocket.listener.WebSocketDataListener;
import org.red5.net.websocket.model.WSMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.smallworlds.util.crypto.AES.decrypt;

/**
 * Handler / router for chat data.
 */
public class WebSocketChatDataListener extends WebSocketDataListener {

    private static final Logger log = LoggerFactory.getLogger(WebSocketChatDataListener.class);

    {
        setProtocol("ws");
    }

    private Router router;

    private static Set<WebSocketConnection> connections = new HashSet<>();

    @Override
    public void onWSConnect(WebSocketConnection conn) {
        log.info("Connect: {}", conn);
        Object query = conn.getQuerystringParameters().get("session");
        if (query != null) {
            conn.setHttpSessionId(query.toString());
        }
        Optional<List<String>> header = Optional.ofNullable(conn.getHeaders().get(WSConstants.WS_HEADER_PROTOCOL));
        if (header.isPresent()) {
            log.debug("Protocol header exists");
            String protocol = header.get().getFirst();
            if (protocol.contains("ws")) {
                log.debug("Chat enabled");
                conn.setProtocol(protocol);
            } else {
                log.info("Chat is not in the connections protocol list");
            }
        }
        connections.add(conn);
    }

    @Override
    public void onWSDisconnect(WebSocketConnection conn) {
        log.info("Disconnect: {}", conn);
        connections.remove(conn);
    }

    @Override
    public void onWSMessage(WSMessage message) {

        // if its protocol doesn't match then skip the message
        if (!protocol.equals(message.getConnection().getProtocol())) {
            log.debug("Skipping message due to protocol mismatch");
            return;
        }
        // get the connection path for routing
        String path = message.getConnection().getPath();
        log.debug("WebSocket connection path: {}", path);
        // assume we have text
        String msg = new String(message.getPayload().array()).trim();
        log.info("onWSMessage: {}\n{}", msg, message.getConnection());
        // do a quick hacky json check
        if (msg.indexOf('{') != -1 && msg.indexOf(':') != -1) {
            log.info("JSON encoded text message");
            // channelName == roomid in most cases
            try {
                JsonObject obj = JsonParser.parseString(msg).getAsJsonObject();
                log.debug("Parsed - keys: {}\ncontent: {}", obj.keySet(), obj);
                // content: is encrypted --- decrypt it
                if (obj.has("content")) {
                    String content = obj.get("content").getAsString();
                    String decryptedContent = decrypt(content);
                    if (decryptedContent == null) {
                        log.warn("Failed to decrypt content for message: {}", content);
                        // keep original content string to avoid losing data
                    } else {
                        // try to parse decrypted content as JSON, otherwise keep as string
                        try {
                            JsonElement parsedContent = JsonParser.parseString(decryptedContent);
                            obj.add("content", parsedContent);
                        } catch (Exception pe) {
                            // not JSON, store as string
                            obj.addProperty("content", decryptedContent);
                        }
                    }
                    // allow WebSocketMethods to handle message using parsed content if it wants to
                    if (WebSocketMethods.handleMessage(obj.getAsJsonObject("content"), message.getConnection(), obj)) {
                        return;
                    }
                }

                log.info("Parsed JSON: {}", obj);


                msg = obj.toString();

                // send to all websocket connections matching this connections path
                sendToAll(path, msg);
                // send to the shared object matching this connections path
                router.route(path, msg);
            } catch (Exception e) {
                log.warn("Exception parsing JSON", e);
            }
        } else {
            log.info("Standard text message");
            // send to all websocket connections matching this connections path
            sendToAll(path, msg);
            // send to the shared object matching this connections path
            router.route(path, msg);
        }
    }

    /**
     * Send message to all connected connections.
     *
     * @param path routable path / name
     * @param message string
     */
    public void sendToAll(String path, String message) {
        for (WebSocketConnection conn : connections) {
            if (path.equals(conn.getPath())) {
                try {
                    conn.send(message);
                } catch (Exception e) {
                    log.warn("Exception sending message", e);
                }
            } else {
                log.trace("Path did not match for message {} != {}", path, conn.getPath());
            }
        }
    }

    public static WebSocketConnection getConnection(String path) {
        for (WebSocketConnection conn : connections) {
            if (path.equals(conn.getPath())) {
                return conn;
            }
        }
        return null;
    }

    public static void sendToConnection(String path, String message, WebSocketConnection conn) {
        if (path.equals(conn.getPath())) {
            try {
                conn.send(message);
            } catch (Exception e) {
                log.warn("Exception sending message", e);
            }
        } else {
            log.trace("Path did not match for message {} != {}", path, conn.getPath());
        }
    }

    public void setRouter(Router router) {
        this.router = router;
        this.router.setWsListener(this);
    }

    @Override
    public void stop() {
        connections.forEach(WebSocketConnection::close);
        connections.clear();
    }
}