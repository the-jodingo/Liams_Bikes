package com.liam.bikes.dao;

import com.liam.bikes.model.Bike;
import java.util.List;
import java.util.Optional;

public interface BikeDao {
    List<Bike> findAll();
    Optional<Bike> findById(int id);
    int count();
}
