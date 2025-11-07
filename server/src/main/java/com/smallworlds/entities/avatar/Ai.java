package com.smallworlds.entities.avatar;

import java.util.ArrayList;

public class Ai extends Avatars
{
    private ArrayList<String> needs;
    private ArrayList<String> needEffects;
    private ArrayList<String> relationshipWithAvatars;
    private ArrayList<String> relationshipWithItems;
    private ArrayList<String> mood;
    private String ownerId;

    public String getOwnerId()
    {
        return ownerId;
    }

    public void setOwnerId(String ownerId)
    {
        this.ownerId = ownerId;
    }

    public ArrayList<String> getNeeds() {
        return needs;
    }

    public void setNeeds(ArrayList<String> needs) {
        this.needs = needs;
    }

    public ArrayList<String> getNeedEffects() {
        return needEffects;
    }

    public void setNeedEffects(ArrayList<String> needEffects) {
        this.needEffects = needEffects;
    }

    public ArrayList<String> getRelationshipWithAvatars() {
        return relationshipWithAvatars;
    }

    public void setRelationshipWithAvatars(ArrayList<String> relationshipWithAvatars) {
        this.relationshipWithAvatars = relationshipWithAvatars;
    }

    public ArrayList<String> getRelationshipWithItems() {
        return relationshipWithItems;
    }

    public void setRelationshipWithItems(ArrayList<String> relationshipWithItems) {
        this.relationshipWithItems = relationshipWithItems;
    }

    public ArrayList<String> getMood() {
        return mood;
    }

    public void setMood(ArrayList<String> mood) {
        this.mood = mood;
    }


}
