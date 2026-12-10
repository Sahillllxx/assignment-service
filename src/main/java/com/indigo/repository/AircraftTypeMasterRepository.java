package com.indigo.repository;

import com.indigo.model.AircraftTypeMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AircraftTypeMasterRepository extends MongoRepository<AircraftTypeMaster, String> {
    List<AircraftTypeMaster> findAllByOrderByIdAsc();
}
