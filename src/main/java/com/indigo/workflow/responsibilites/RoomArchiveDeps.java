package com.indigo.workflow.responsibilites;

import com.indigo.mapper.ArchiveEventMapper;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.ArchiveAssignmentCacheClient;
import com.indigo.service.ArchiveProcessor;
import com.indigo.service.ArchivePersistenceProcessor;
import com.indigo.service.FlightAssignmentPublisher;
import com.indigo.workflow.validations.RoomArchiveValidator;
import org.springframework.stereotype.Component;

@Component
public record RoomArchiveDeps(
        RoomArchiveValidator validator,
        FlightAssignmentRepository assignmentRepository,
        ArchiveProcessor archiveProcessor,
        ArchivePersistenceProcessor archivePersistenceProcessor,
        ArchiveAssignmentCacheClient archiveCacheClient,
        ArchiveEventMapper eventMapper,
        FlightAssignmentPublisher publisher
) {
}
