package com.indigo.repository;

import com.indigo.model.AircraftTypeMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AircraftTypeMasterRepository extends MongoRepository<AircraftTypeMaster, String> {
}
