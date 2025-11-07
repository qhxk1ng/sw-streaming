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
        String type = obj.get("action").getAsString();
//        String data = obj.get("data").getAsString();
        String path = jsonObject.get("path").getAsString();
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
        // get the online users
        // send response back
        JsonObject response = new JsonObject();
        response.addProperty("action", "onlineUsers");
        // get online count from red5 server getTotalConnections
        SwmsCore.getTotalConnections(SwmsCore.appScope);
        response.addProperty("onlineUsers", SwmsCore.getTotalConnections(SwmsCore.appScope));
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
        // path is the space url: /space/:id/
        // get the space id
        String[] parts = path.split("/");
        String spaceId = parts[2];
        // get the space name from the space id
        // if space is int use SpaceDaoImpl.selectById
        // if space is string use SpaceDaoImpl.selectByAlias
        Spaces spaces;
        // if space is int use SpaceDaoImpl.selectById
        if (spaceId.matches("\\d+")) {
            spaces = SpacesDaoImpl.selectById(Integer.parseInt(spaceId));
        } else {
            // if space is string use SpaceDaoImpl.selectByAlias
            spaces = SpacesDaoImpl.selectByAlias(spaceId);
        }

        String spaceName = spaces.getName();
        // send response back like if (data?.action === 'spaceNameResponse') {
        //    spaceName.value = data.spaceName || 'Unknown Space'
        //  }
        JsonObject response = new JsonObject();

        response.addProperty("action", "spaceNameResponse");
        response.addProperty("spaceName", spaceName);

        //Change path var to the connection path
        path = connection.getPath();
        WebSocketChatDataListener.sendToConnection(path, encrypt(response.toString()), connection);
    }
}
