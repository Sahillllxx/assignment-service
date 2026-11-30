package com.indigo.compute.query.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.indigo.compute.index.model.AssignmentIndexSnapshot;
import com.indigo.compute.index.model.DeskAssignmentRule;
import com.indigo.compute.query.QueryIndexLookup;
import com.indigo.compute.util.TerminalNormalizer;
import com.indigo.model.event.FlightRoomDetails;

@Component
@Order(1)
public class StationDeskMatchStrategy implements DeskMatchStrategy {
    
    @Override
    public boolean supports(FlightRoomDetails room) {
        return room != null && (StringUtils.hasText(room.getStartStation()) || StringUtils.hasText(room.getEndStation()));
    }

    @Override
    public List<DeskAssignmentRule> match(FlightRoomDetails room, AssignmentIndexSnapshot indexes) {
        if (Objects.isNull(indexes) || CollectionUtils.isEmpty(indexes.getStationIndexes())) {
            return List.of();
        }

        List<DeskAssignmentRule> matches = new ArrayList<>();

        addMatches(matches, indexes, room.getStartStation(), room.getStartTerminal());
        addMatches(matches, indexes, room.getEndStation(), room.getEndTerminal());

        return matches;
    }

    private void addMatches(List<DeskAssignmentRule> matches, AssignmentIndexSnapshot indexes, String station, String terminal) {
        List<DeskAssignmentRule> stationMatches = QueryIndexLookup.values(indexes.getStationIndexes(), station);
        if (stationMatches.isEmpty()) {
            return;
        }

        if (!StringUtils.hasText(terminal)) {
            matches.addAll(stationMatches);
            return;
        }

        String normalizedTerminal = TerminalNormalizer.normalize(terminal);
        stationMatches.stream()
                .filter(Objects::nonNull)
                .filter(rule -> matchesTerminal(rule.getNormalizedTerminalNames(), normalizedTerminal))
                .forEach(matches::add);
    }

    private boolean matchesTerminal(Set<String> configuredTerminals, String normalizedTerminal) {
        return CollectionUtils.isEmpty(configuredTerminals) || configuredTerminals.contains(normalizedTerminal);
    }
}