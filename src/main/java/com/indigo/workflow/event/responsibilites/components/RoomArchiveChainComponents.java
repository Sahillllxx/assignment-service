package com.indigo.workflow.event.responsibilites.components;

import com.indigo.mapper.ArchiveEventMapper;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.cache.ArchiveAssignmentCacheClient;
import com.indigo.processor.ArchiveProcessor;
import com.indigo.service.persistence.ArchivePersistenceService;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.workflow.validations.event.RoomArchiveValidator;
import org.springframework.stereotype.Component;

@Component
public record RoomArchiveChainComponents(
        RoomArchiveValidator validator,
        FlightAssignmentRepository assignmentRepository,
        ArchiveProcessor archiveProcessor,
        ArchivePersistenceService archivePersistenceService,
        ArchiveAssignmentCacheClient archiveCacheClient,
        ArchiveEventMapper eventMapper,
        FlightAssignmentPublisher publisher
) {
}
