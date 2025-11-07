package com.smallworlds.games;

import java.util.ArrayList;

public class GameEvent {
    public String id;
    public ArrayList<Object> data;

    public GameEvent()
    {
        super();
    }
    public GameEvent(String id, ArrayList<Object> data)
    {
        this.id = id;
        this.data = data;
    }
}
