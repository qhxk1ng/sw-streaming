package com.smallworlds.websocket;

import com.google.gson.JsonObject;
import com.smallworlds.SwmsCore;
import com.smallworlds.daoimpl.SpacesDaoImpl;
import com.smallworlds.entities.Spaces;
import com.smallworlds.entities.User;
import org.red5.net.websocket.WebSocketConnection;

import static com.smallworlds.daoimpl.UserDaoImpl.selectBySWSID;
import static com.smallworlds.util.crypto.AES.encrypt;

public class WebSocketMethods {

    public static boolean handleMessage(JsonObject obj, WebSocketConnection connection, JsonObject jsonObject) {
        //[INFO] [http-nio2-0.0.0.0-5080-exec-3] com.smallworlds.websocket.WebSocketChatDataListener - Key: content Value: {"type":"profile","action":"update","data":{}}
        // obj = {"type":"profile","action":"update","data":{}}
        String type = obj.has("action") ? obj.get("action").getAsString() : "";
        String path = jsonObject.has("path") ? jsonObject.get("path").getAsString() : "";
        return switch (type) {
            case "getSpaceName" -> {
                handleSpaceName(obj, connection, path);
                yield true;
            }
            case "getOnlineUsers" -> {
                handleOnlineUsers(connection);
                yield true;
            }
//            case "leave":
//                handleLeaveMessage(obj, connection);
//                break;
            default -> false;
        };
    }

    public static void handleOnlineUsers(WebSocketConnection connection) {
        JsonObject response = new JsonObject();
        response.addProperty("action", "onlineUsers");
        int count = WebSocketChatDataListener.getConnectionCount();
        if (SwmsCore.appScope != null) {
            try {
                count = Math.max(count, SwmsCore.getTotalConnections(SwmsCore.appScope));
            } catch (Exception ignored) {}
        }
        response.addProperty("onlineUsers", count);
        WebSocketChatDataListener.sendToConnection(connection.getPath(), encrypt(response.toString()), connection);
    }

    public static void handleBalance(WebSocketConnection connection) {
        // get the balance from the user
        // send response back
        User user = selectBySWSID(connection.getHttpSessionId());
        JsonObject response = new JsonObject();
        response.addProperty("action", "userBalanceUpdate");
        assert user != null;
        response.addProperty("goldBalance", user.getGoldBalance());
        response.addProperty("tokensBalance", user.getTokenBalance());
        WebSocketChatDataListener.sendToConnection(connection.getPath(), encrypt(response.toString()), connection);
    }

    public static void handleSpaceName(JsonObject obj, WebSocketConnection connection, String path) {
        String[] parts = path.split("/");
        String spaceId = parts.length > 2 ? parts[2] : (parts.length > 1 ? parts[1] : "");
        Spaces spaces = null;
        try {
            if (!spaceId.isEmpty() && spaceId.matches("\\d+")) {
                spaces = SpacesDaoImpl.selectById(Integer.parseInt(spaceId));
            } else if (!spaceId.isEmpty()) {
                spaces = SpacesDaoImpl.selectByAlias(spaceId);
            }
        } catch (Exception ignored) {}

        String spaceName = (spaces != null && spaces.getName() != null) ? spaces.getName() : "SmallWorlds Space";
        JsonObject response = new JsonObject();
        response.addProperty("action", "spaceNameResponse");
        response.addProperty("spaceName", spaceName);
        WebSocketChatDataListener.sendToConnection(connection.getPath(), encrypt(response.toString()), connection);
    }
}
