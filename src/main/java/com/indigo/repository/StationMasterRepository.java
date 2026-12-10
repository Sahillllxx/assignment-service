package com.indigo.repository;

import com.indigo.model.StationMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StationMasterRepository extends MongoRepository<StationMaster, String> {
    List<StationMaster> findAllByOrderByStationNameAsc();
}
