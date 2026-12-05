package com.indigo.repository;

import com.indigo.model.FlightAssignment;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public final class AssignmentUpsertWriter {
    private final MongoTemplate mongoTemplate;

    public FlightAssignment upsert(String flightId, FlightAssignment updated, boolean writeDesks, boolean writeUsers) {
        Instant now = Instant.now();
        Update update = new Update()
                .set("assignments", updated.getAssignments())
                .set("updatedAt", now)
                .setOnInsert("isActive", true)
                .setOnInsert("createdAt", now);
        if (writeDesks) {
            update.set("assignedDeskIds", updated.getAssignedDeskIds());
        } else {
            update.setOnInsert("assignedDeskIds", List.of());
        }
        if (writeUsers) {
            update.set("assignedUserIds", updated.getAssignedUserIds());
        } else {
            update.setOnInsert("assignedUserIds", List.of());
        }
        return mongoTemplate.findAndModify(Query.query(Criteria.where("flightId").is(flightId)), update,
                FindAndModifyOptions.options().upsert(true).returnNew(true), FlightAssignment.class);
    }
}
