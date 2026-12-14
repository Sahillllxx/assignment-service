package com.indigo.service.query;

import com.indigo.model.FlightAssignment;
import com.indigo.model.FlightRoomDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public final class ActiveFlightAssignmentQuery {
    private final MongoTemplate mongoTemplate;

    public List<FlightRoomDocument> activeRooms() {
        return mongoTemplate.find(Query.query(Criteria.where("roomStatus").is("ACTIVE")), FlightRoomDocument.class);
    }

    public List<FlightAssignment> activeAssignments() {
        return mongoTemplate.find(Query.query(Criteria.where("isActive").is(true)), FlightAssignment.class);
    }

    public List<FlightAssignment> assignments(List<String> flightIds) {
        if (flightIds.isEmpty()) {
            return List.of();
        }
        return mongoTemplate.find(Query.query(Criteria.where("flightId").in(flightIds)), FlightAssignment.class);
    }
}
