package com.indigo.workflow.api;

import com.indigo.adapters.DeskConfigDeleteAdapter;
import com.indigo.adapters.context.DeskConfigDeleteContext;
import com.indigo.compute.AssignmentIndexPipeline;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.design.ProcessingResult;
import com.indigo.design.cor.ChainDecision;
import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.conditional.ConditionalResponsibility;
import com.indigo.design.cor.responsibilities.persistence.command.PersistenceResponsibility;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.dto.DeskConfigDeleteRequest;
import com.indigo.processor.api.DeskConfigDeletePreparationProcessor;
import com.indigo.repository.DeskAssignmentConfigRepository;
import com.indigo.service.DeskConfigReevaluationService;
import com.indigo.workflow.validations.api.DeskConfigDeleteValidator;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public final class DeskConfigDeleteWorkflow {

    private final ApiWorkFlowProcessor<DeskConfigDeleteRequest, DeskConfigDeleteContext> processor;

    public DeskConfigDeleteWorkflow(DeskConfigDeleteAdapter adapter,
                                    DeskConfigDeleteValidator validator,
                                    DeskAssignmentConfigRepository repository,
                                    DeskConfigDeletePreparationProcessor preparationProcessor,
                                    AssignmentIndexPipeline pipeline,
                                    DeskConfigReevaluationService reevaluationService) {

        ResponsibilityChain<DeskConfigDeleteContext> chain = new ResponsibilityChain<>(List.of(
                requestValidator(validator),
                query(repository),
                whenConfigExists(preparationProcessor(preparationProcessor)),
                whenConfigExists(persist(repository)),
                whenConfigExists(rebuildIndexes(pipeline)),
                whenConfigExists(reevaluate(reevaluationService))
        ));
        processor = new ApiWorkFlowProcessor<>(adapter, chain);
    }

    private PersistenceResponsibility<DeskConfigDeleteContext, DeskAssignmentConfig, DeskAssignmentConfig> persist(DeskAssignmentConfigRepository repository) {
        return new PersistenceResponsibility<>(
                repository::save,
                context -> Optional.of(context.getExistingConfig()),
                DeskConfigDeleteContext::setSavedConfig);
    }

    private ProcessingResponsibility<DeskConfigDeleteContext> preparationProcessor(DeskConfigDeletePreparationProcessor preparationProcessor) {
        return new ProcessingResponsibility<>(preparationProcessor::prepare);
    }

    private PersistenceQueryResponsibility<DeskConfigDeleteContext, String, Optional<DeskAssignmentConfig>> query(DeskAssignmentConfigRepository repository) {
        return new PersistenceQueryResponsibility<>(repository::findNonDeletedByDeskId,
                DeskConfigDeleteContext::getDeskId,
                (context, result) -> context.setExistingConfig(result.orElse(null)));
    }

    private ValidatorResponsibility<DeskConfigDeleteContext> requestValidator(DeskConfigDeleteValidator validator) {
        return new ValidatorResponsibility<>(validator,
                (context, result) -> context.setValidationError(result.validations().get(0)));
    }

    private Responsibility<DeskConfigDeleteContext> whenConfigExists(Responsibility<DeskConfigDeleteContext> responsibility) {
        return new ConditionalResponsibility<>(context -> context.getExistingConfig() != null, responsibility);
    }

    private Responsibility<DeskConfigDeleteContext> rebuildIndexes(AssignmentIndexPipeline pipeline) {
        return new ProcessingResponsibility<>(context -> {
            Objects.requireNonNull(context.getSavedConfig(), "Saved configuration is required");
            pipeline.orchestrate();
            return ChainDecision.CONTINUE;
        });
    }

    private Responsibility<DeskConfigDeleteContext> reevaluate(DeskConfigReevaluationService service) {
        return new ProcessingResponsibility<>(context -> {
            service.reevaluateDeleted(context.getSavedConfig().getDeskId());
            return ChainDecision.CONTINUE;
        });
    }

    public ProcessingResult<DeskConfigDeleteContext> process(DeskConfigDeleteRequest request) {
        return processor.process(request);
    }
}
