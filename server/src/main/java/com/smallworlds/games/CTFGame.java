package com.smallworlds.games;

import org.red5.io.utils.ObjectMap;

import java.util.ArrayList;

public class CTFGame {
    public ArrayList<Object> GameData = new ArrayList<>();
    public ArrayList<Object> Teams = new ArrayList<>();
    public ObjectMap<Object,Object> TeamData = new ObjectMap<>();
    public ArrayList<Object> TeamDataReference = new ArrayList<>();
    public ArrayList<Object> PlayerData = new ArrayList<>();
    public ArrayList<Object> FlagDataReference = new ArrayList<>();

    public CTFGame()
    {
        super();
        this.GameData.add("Teams");
        this.TeamData.put("id", "Red");
        this.TeamData.put("name", "Red");


    }

}
