package com.indigo.processor.api;

import com.indigo.adapters.context.DeskConfigSaveContext;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.design.cor.ChainDecision;
import com.indigo.dto.DeskConfigPayload;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public final class DeskConfigPreparationProcessor {
    public ChainDecision prepare(DeskConfigSaveContext context) {
        DeskConfigPayload request = context.getRequest();
        DeskAssignmentConfig config = context.getExistingConfig();
        Instant now = Instant.now();
        if (config == null) {
            config = DeskAssignmentConfig.builder()
                    .deskId(request.getDeskId())
                    .isDeleted(false)
                    .createdBy(context.getActorId())
                    .createdAt(now)
                    .build();
        }
        config.setDeskName(request.getDeskName());
        config.setSubDepartmentId(request.getSubDepartmentId());
        config.setCriteriaType(request.getCriteriaType());
        config.setSelectedZones(request.getSelectedZones());
        config.setSelectedStations(request.getSelectedStations());
        config.setSelectedTails(request.getSelectedTails());
        config.setSelectedAircraftTypes(request.getSelectedAircraftTypes());
        config.setSelectedFlightTypes(request.getSelectedFlightTypes());
        config.setUpdatedBy(context.getActorId());
        config.setUpdatedAt(now);
        config.setActive(true);
        context.setPreparedConfig(config);
        return ChainDecision.CONTINUE;
    }
}
