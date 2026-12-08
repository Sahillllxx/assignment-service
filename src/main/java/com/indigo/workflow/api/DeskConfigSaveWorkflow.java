package com.indigo.workflow.api;

import com.indigo.adapters.DeskConfigSaveAdapter;
import com.indigo.adapters.context.DeskConfigSaveContext;
import com.indigo.compute.AssignmentIndexPipeline;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.design.ProcessingResult;
import com.indigo.design.cor.ChainDecision;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.persistence.command.PersistenceResponsibility;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.dto.DeskConfigSaveRequest;
import com.indigo.processor.api.DeskConfigPreparationProcessor;
import com.indigo.repository.DeskAssignmentConfigRepository;
import com.indigo.service.DeskConfigReevaluationService;
import com.indigo.workflow.validations.api.DeskConfigSaveValidator;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Objects;

@Component
public final class DeskConfigSaveWorkflow {
    private final ApiWorkFlowProcessor<DeskConfigSaveRequest, DeskConfigSaveContext> processor;

    public DeskConfigSaveWorkflow(DeskConfigSaveAdapter adapter,
                                  DeskConfigPreparationProcessor preparationProcessor,
                                  DeskConfigSaveValidator validator,
                                  DeskAssignmentConfigRepository repository,
                                  AssignmentIndexPipeline pipeline,
                                  DeskConfigReevaluationService reevaluationService) {

        ResponsibilityChain<DeskConfigSaveContext> chain = new ResponsibilityChain<>(List.of(
                requestValidator(validator),
                deskConfigQuery(repository),
                configBuilderProcessor(preparationProcessor),
                deskConfigSave(repository),
                rebuildAssignmentIndexes(pipeline),
                revaluateProcessor(reevaluationService)
        ));
        processor = new ApiWorkFlowProcessor<>(adapter, chain);
    }

    private ProcessingResponsibility<DeskConfigSaveContext> rebuildAssignmentIndexes(AssignmentIndexPipeline pipeline) {
        return new ProcessingResponsibility<>(context -> {
            Objects.requireNonNull(context.getSavedConfig(), "Saved configuration is required");
            context.setIndexSnapshot(pipeline.orchestrate());
            return ChainDecision.CONTINUE;
        });
    }

    private ProcessingResponsibility<DeskConfigSaveContext> revaluateProcessor(DeskConfigReevaluationService reevaluationService) {
        return new ProcessingResponsibility<>(context -> {
            reevaluationService.reevaluate(context.getSavedConfig().getDeskId(), context.getIndexSnapshot());
            return ChainDecision.CONTINUE;
        });
    }

    private ProcessingResponsibility<DeskConfigSaveContext> configBuilderProcessor(DeskConfigPreparationProcessor preparationProcessor) {
        return new ProcessingResponsibility<>(preparationProcessor::prepare);
    }

    private PersistenceResponsibility<DeskConfigSaveContext, DeskAssignmentConfig, DeskAssignmentConfig> deskConfigSave(
            DeskAssignmentConfigRepository repository) {
        return new PersistenceResponsibility<>(
                repository::save,
                context -> Optional.ofNullable(context.getPreparedConfig()),
                DeskConfigSaveContext::setSavedConfig);
    }

    private PersistenceQueryResponsibility<DeskConfigSaveContext, String, Optional<DeskAssignmentConfig>> deskConfigQuery(DeskAssignmentConfigRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findNonDeletedByDeskId,
                context -> context.getRequest().getDeskId(),
                (context, result) -> context.setExistingConfig(result.orElse(null)));
    }

    private ValidatorResponsibility<DeskConfigSaveContext> requestValidator(DeskConfigSaveValidator validator) {
        return new ValidatorResponsibility<>(validator,
                (context, result) -> context.setValidationError(result.validations().get(0)));
    }

    public ProcessingResult<DeskConfigSaveContext> process(DeskConfigSaveRequest request) {
        return processor.process(request);
    }
}
