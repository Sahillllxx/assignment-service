package com.indigo.repository;

import com.indigo.compute.extract.model.DeskAssignmentConfig;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DeskAssignmentConfigRepository extends MongoRepository<DeskAssignmentConfig, String> {
    @Query("{ 'deskId': ?0, 'isDeleted': false }")
    Optional<DeskAssignmentConfig> findNonDeletedByDeskId(String deskId);
    List<DeskAssignmentConfig> findByIsDeletedFalse();
    List<DeskAssignmentConfig> findBySubDepartmentIdAndIsDeletedFalse(String subDepartmentId);


    Optional<DeskAssignmentConfig> findByDeskIdAndIsDeletedFalse(String deskId);
}
