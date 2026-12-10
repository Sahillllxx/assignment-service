package com.indigo.repository;

import com.indigo.model.AircraftMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AircraftMasterRepository extends MongoRepository<AircraftMaster, String> {
}
