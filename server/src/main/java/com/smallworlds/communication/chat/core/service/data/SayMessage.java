package com.smallworlds.communication.chat.core.service.data;

import org.red5.io.utils.ObjectMap;

import java.util.Date;

public class SayMessage extends ObjectMap<Object, Object> {

    public SayMessage() {
        super();
    }

    public SayMessage(String text, String senderId, boolean sticky) {

        super.put("type", "says");
        super.put("text", text);
        super.put("toId", null);
        super.put("conversationId", null);
        super.put("senderId", senderId);
        super.put("time", new Date());
        super.put("sticky", sticky);
    }

}
