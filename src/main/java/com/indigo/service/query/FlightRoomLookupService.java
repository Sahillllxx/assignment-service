package com.indigo.service.query;

import com.indigo.model.FlightRoomDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public final class FlightRoomLookupService {
    private static final String FLIGHT_ROOMS_COLLECTION = "flight_rooms";
    private final MongoTemplate mongoTemplate;

    public Optional<FlightRoomDocument> findByFlightId(String flightId) {
        FlightRoomDocument room = mongoTemplate.findById(flightId, FlightRoomDocument.class, FLIGHT_ROOMS_COLLECTION);
        if (room != null) {
            return Optional.of(room);
        }
        Query query = Query.query(Criteria.where("legId").is(flightId));
        return Optional.ofNullable(mongoTemplate.findOne(query, FlightRoomDocument.class, FLIGHT_ROOMS_COLLECTION));
    }
}
