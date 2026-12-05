package com.indigo.service.persistence;

import com.indigo.design.cor.ChainDecision;
import com.indigo.model.FlightAssignment;
import com.indigo.adapters.context.RoomArchiveContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public final class ArchivePersistenceService {
    private final MongoTemplate mongoTemplate;

    public ChainDecision save(RoomArchiveContext context) {
        Instant now = Instant.now();
        Query query = Query.query(new Criteria().andOperator(
                Criteria.where("flightId").is(context.getId()),
                new Criteria().orOperator(Criteria.where("isActive").is(true), Criteria.where("isActive").exists(false))));
        FlightAssignment before = mongoTemplate.findAndModify(query,
                new Update().set("isActive", false).set("updatedAt", now),
                FindAndModifyOptions.options().returnNew(false), FlightAssignment.class);
        if (before == null) {
            log.info("Assignment is no longer active for flightId={}, skipping archive", context.getId());
            return ChainDecision.STOP;
        }
        context.setPreviousDeskIds(copy(before.getAssignedDeskIds()));
        context.setPreviousUserIds(copy(before.getAssignedUserIds()));
        before.setActive(false);
        before.setUpdatedAt(now);
        context.setSavedAssignment(before);
        return ChainDecision.CONTINUE;
    }

    private List<String> copy(List<String> ids) {
        return ids == null ? List.of() : new ArrayList<>(ids);
    }
}
