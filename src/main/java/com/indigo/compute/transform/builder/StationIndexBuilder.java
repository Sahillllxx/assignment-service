package com.indigo.compute.transform.builder;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.compute.index.model.AssignmentCriteriaType;
import com.indigo.compute.index.model.AssignmentIndexSnapshot;
import com.indigo.compute.index.model.DeskAssignmentRule;
import com.indigo.compute.transform.DefaultIndexGenerationService;
import com.indigo.compute.transform.model.IndexBuildContext;
import com.indigo.compute.util.TerminalNormalizer;

@Component
public class StationIndexBuilder implements IndexBuilder {
    @Override
    public void buildIndexes(IndexBuildContext context, AssignmentIndexSnapshot target) {
        if (CollectionUtils.isEmpty(context.configs())) {
            target.setStationIndexes(Map.of());
            return;
        }
        target.setStationIndexes(context.configs().stream()
                .filter(Objects::nonNull)
                .filter(config -> AssignmentCriteriaType.STATION.matches(config.getCriteriaType()))
                .flatMap(this::unwindByStation)
                .collect(Collectors.groupingBy(Map.Entry::getKey, LinkedHashMap::new,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList()))));
    }

    private Stream<Map.Entry<String, DeskAssignmentRule>> unwindByStation(DeskAssignmentConfig config) {
        if (CollectionUtils.isEmpty(config.getSelectedStations())) {
            return Stream.empty();
        }

        Map<String, Set<String>> terminalsByStation = new LinkedHashMap<>();
        Set<String> wildcardStations = new HashSet<>();

        for (DeskAssignmentConfig.StationTerminalSelection selection : config.getSelectedStations()) {
            if (selection == null || !StringUtils.hasText(selection.getIata())) {
                continue;
            }
            String station = selection.getIata().trim().toUpperCase(Locale.ROOT);
            Set<String> normalizedTerminals = TerminalNormalizer.normalizeAll(selection.getTerminalNames());
            if (normalizedTerminals.isEmpty()) {
                wildcardStations.add(station);
                terminalsByStation.put(station, Set.of());
            } else if (!wildcardStations.contains(station)) {
                terminalsByStation.computeIfAbsent(station, key -> new LinkedHashSet<>()).addAll(normalizedTerminals);
            }
        }

        return terminalsByStation.entrySet().stream()
                .map(entry -> Map.entry(
                        entry.getKey(),
                        DefaultIndexGenerationService.toStationRule(config, entry.getValue())));
    }
}