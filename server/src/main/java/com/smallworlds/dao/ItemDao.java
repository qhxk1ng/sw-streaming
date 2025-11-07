package com.smallworlds.dao;
import com.smallworlds.entities.Items;
import org.red5.server.api.scope.IScope;

public interface ItemDao
{
    Items getItemsFromSpace(IScope roomScope, int spaceID);
    Items getItemsFromID(String item_id);
}
