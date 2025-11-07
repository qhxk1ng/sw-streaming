package com.smallworlds;

import org.red5.io.utils.ObjectMap;

public interface ChatI
{
    public ObjectMap<Object,Object> emote(Object[] chat);
    public ObjectMap<Object,Object> say(Object[] chat);

}
