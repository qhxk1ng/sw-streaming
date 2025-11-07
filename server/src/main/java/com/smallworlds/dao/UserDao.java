package com.smallworlds.dao;
import com.smallworlds.entities.User;

public interface UserDao {
    User selectBySWSID(String session);
}
