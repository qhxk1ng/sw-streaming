package com.smallworlds.communication.chat.core.service.data;

import java.util.Date;

public class EmoteMessage extends SayMessage {

    public EmoteMessage() {
        super();
    }
    public EmoteMessage(String text, String senderId, boolean sticky, String type) {
        super.put("type", type);
        super.put("text", text);
        super.put("toId", null);
        super.put("conversationId", null);
        super.put("senderId", senderId);
        super.put("time", new Date());
        super.put("sticky", sticky);
    }
}
