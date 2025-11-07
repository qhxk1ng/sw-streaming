package com.smallworlds.dao;
import com.smallworlds.entities.Spaces;

public interface SpaceDao {

	static Spaces selectById(int id) {
		return null;
	}

	Spaces selectModelById(int id);

}
