package com.indigo.compute.transform.model;

import java.util.Collection;
import com.indigo.compute.extract.model.AircraftMaster;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.compute.index.model.DeskAssignmentRule;

/** In-memory inputs shared by all builders during one generation. */
public record IndexBuildContext(Collection<DeskAssignmentConfig> configs,
        Collection<DeskAssignmentRule> rules,
        Collection<AircraftMaster> aircraftMasters) {
}