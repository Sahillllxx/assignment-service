package com.indigo.repository;

import com.indigo.model.AircraftMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AircraftMasterRepository extends MongoRepository<AircraftMaster, String> {
    List<AircraftMaster> findAllByOrderByZoneAsc();
}
