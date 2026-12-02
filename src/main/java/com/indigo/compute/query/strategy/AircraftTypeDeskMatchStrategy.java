package com.indigo.compute.query.strategy;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.indigo.compute.index.model.AssignmentIndexSnapshot;
import com.indigo.compute.index.model.DeskAssignmentRule;
import com.indigo.compute.query.QueryIndexLookup;
import com.indigo.model.event.FlightRoomDetails;

@Component
@Order(3)
public class AircraftTypeDeskMatchStrategy implements DeskMatchStrategy {
    @Override
    public boolean supports(FlightRoomDetails room) {
        return room != null && StringUtils.hasText(room.getAircraftType());
    }

    @Override
    public List<DeskAssignmentRule> match(FlightRoomDetails room, AssignmentIndexSnapshot indexes) {
        if (Objects.isNull(indexes) || !supports(room) || CollectionUtils.isEmpty(indexes.getAircraftTypeIndexes())) {
            return List.of();
        }

        List<DeskAssignmentRule> typeMatches =
                QueryIndexLookup.values(indexes.getAircraftTypeIndexes(), room.getAircraftType());
        if (typeMatches.isEmpty()) {
            return List.of();
        }

        String normalizedFlightType = normalizeFlightType(room.getFlightType());
        return typeMatches.stream()
                .filter(Objects::nonNull)
                .filter(rule -> matchesFlightType(rule.getNormalizedFlightTypes(), normalizedFlightType))
                .toList();
    }

    private boolean matchesFlightType(Set<String> configuredFlightTypes, String normalizedFlightType) {
        if (CollectionUtils.isEmpty(configuredFlightTypes)) {
            return true;
        }
        return !normalizedFlightType.isEmpty() && configuredFlightTypes.contains(normalizedFlightType);
    }

    private String normalizeFlightType(String flightType) {
        return StringUtils.hasText(flightType) ? flightType.trim().toUpperCase(Locale.ROOT) : "";
    }
}