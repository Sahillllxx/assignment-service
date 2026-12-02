package com.indigo.compute.transform;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.indigo.compute.extract.model.AssignmentSourceData;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.compute.index.model.AssignmentCriteriaType;
import com.indigo.compute.index.model.AssignmentIndexSnapshot;
import com.indigo.compute.index.model.DeskAssignmentRule;
import com.indigo.compute.transform.builder.IndexBuilder;
import com.indigo.compute.transform.model.IndexBuildContext;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DefaultIndexGenerationService implements IndexGenerationService {
    private final List<IndexBuilder> indexBuilders;

    @Override
    public AssignmentIndexSnapshot generate(AssignmentSourceData data) {
        List<DeskAssignmentRule> rules = data.configs().stream()
                .filter(Objects::nonNull)
                .filter(config -> !AssignmentCriteriaType.STATION.matches(config.getCriteriaType()))
                .map(DefaultIndexGenerationService::toRule)
                .toList();
        IndexBuildContext context = new IndexBuildContext(data.configs(), rules, data.aircraftMasters());
        AssignmentIndexSnapshot snapshot = new AssignmentIndexSnapshot();
        indexBuilders.forEach(builder -> builder.buildIndexes(context, snapshot));
        return snapshot;
    }

    /** Copy common source fields without station selections. */
    public static DeskAssignmentRule toRule(DeskAssignmentConfig source) {
        if (source == null) {
            return null;
        }
        return DeskAssignmentRule.builder()
                .id(source.getId()).deskId(source.getDeskId()).deskName(source.getDeskName())
                .subDepartmentId(source.getSubDepartmentId()).criteriaType(source.getCriteriaType())
                .selectedZones(copy(source.getSelectedZones()))
                .selectedTails(copy(source.getSelectedTails()))
                .selectedAircraftTypes(copy(source.getSelectedAircraftTypes()))
                .normalizedFlightTypes(normalizeUpperSet(source.getSelectedFlightTypes()))
                .isActive(source.isActive()).isDeleted(source.isDeleted())
                .createdBy(source.getCreatedBy()).createdAt(source.getCreatedAt())
                .updatedBy(source.getUpdatedBy()).updatedAt(source.getUpdatedAt()).build();
    }

    public static DeskAssignmentRule toStationRule(DeskAssignmentConfig source, Set<String> normalizedTerminalNames) {
        DeskAssignmentRule rule = toRule(source);
        if (rule != null) {
            rule.setNormalizedTerminalNames(normalizedTerminalNames);
        }
        return rule;
    }

    private static <T> List<T> copy(List<T> values) {
        return values == null ? null : new ArrayList<>(values);
    }

    private static Set<String> normalizeUpperSet(List<String> values) {
        if (CollectionUtils.isEmpty(values)) {
            return Set.of();
        }
        return values.stream()
                .filter(StringUtils::hasText)
                .map(value -> value.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}