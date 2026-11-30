package com.indigo.compute.query.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import com.indigo.compute.index.model.AssignmentIndexSnapshot;
import com.indigo.compute.index.model.DeskAssignmentRule;
import com.indigo.compute.query.QueryIndexLookup;
import com.indigo.model.event.FlightRoomDetails;

@Component
@Order(2)
public class AircraftRegistrationDeskMatchStrategy implements DeskMatchStrategy {
    @Override
    public boolean supports(FlightRoomDetails room) {
        return room != null && StringUtils.hasText(room.getAircraftRegistration());
    }

    @Override
    public List<DeskAssignmentRule> match(FlightRoomDetails room, AssignmentIndexSnapshot indexes) {
        if (Objects.isNull(indexes) || !supports(room)) {
            return List.of();
        }

        String registration = room.getAircraftRegistration();
        List<DeskAssignmentRule> tailRules = QueryIndexLookup.values(indexes.getAircraftRegistrationIndexes(), registration);

        String zone = QueryIndexLookup.value(indexes.getAircraftZoneIndexes(), registration);
        List<DeskAssignmentRule> zoneRules = QueryIndexLookup.values(indexes.getZoneIndexes(), zone);

        List<DeskAssignmentRule> matches = new ArrayList<>(tailRules.size() + zoneRules.size());
        matches.addAll(tailRules);
        matches.addAll(zoneRules);

        return matches;
    }
}