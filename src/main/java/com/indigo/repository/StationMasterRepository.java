package com.indigo.repository;

import com.indigo.model.StationMaster;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface StationMasterRepository extends MongoRepository<StationMaster, String> {
}
