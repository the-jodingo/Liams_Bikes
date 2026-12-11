package com.liam.bikes.dao;

import com.liam.bikes.model.Gear;
import java.util.List;

public interface GearDao {
    List<Gear> findAll();
}
