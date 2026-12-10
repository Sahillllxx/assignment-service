package com.indigo.controller;

import com.indigo.adapters.context.DeskConfigSaveContext;
import com.indigo.adapters.context.DeskConfigDeleteContext;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.design.ProcessingResult;
import com.indigo.design.cor.ChainDecision;
import com.indigo.dto.CommonResponse;
import com.indigo.dto.DeskConfigPayload;
import com.indigo.dto.DeskConfigSaveRequest;
import com.indigo.dto.DeskConfigDeleteRequest;
import com.indigo.service.DeskConfigService;
import com.indigo.workflow.api.DeskConfigSaveWorkflow;
import com.indigo.workflow.api.DeskConfigDeleteWorkflow;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

import static com.indigo.util.ApiUtils.resolveActorId;

@RestController
@RequestMapping("/api/v1/desk-assignments-config")
@RequiredArgsConstructor
public class DeskAssignmentConfigController {
    private final DeskConfigSaveWorkflow workflow;
    private final DeskConfigDeleteWorkflow deleteWorkflow;
    private final DeskConfigService configService;

    @PostMapping
    public ResponseEntity<CommonResponse<DeskAssignmentConfig>> upsertConfig(@RequestBody DeskConfigPayload request,
                                                                             @RequestHeader(value = "x-user-id", required = false) String headerUserId,
                                                                             Principal principal) {
        ProcessingResult<DeskConfigSaveContext> result = workflow.process(new DeskConfigSaveRequest(request, resolveActorId(headerUserId, principal)));
        if (result.decision() == ChainDecision.STOP) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(CommonResponse.error(result.state().getValidationError()));
        }
        return ResponseEntity.ok(CommonResponse.success(result.state().getSavedConfig(), "Desk assignment configuration saved successfully"));
    }

    @GetMapping("/desk/{deskId}")
    public CommonResponse<DeskAssignmentConfig> getConfigByDeskId(@PathVariable String deskId) {
        return configService.getConfigByDeskId(deskId)
                .map(config -> CommonResponse.success(config, "Fetched desk assignment configuration"))
                .orElse(CommonResponse.success("No assignment configuration found for desk"));
    }

    @GetMapping
    public CommonResponse<List<DeskAssignmentConfig>> listConfigs(@RequestHeader(value = "x-sub-dept-code", required = false, defaultValue = "PLATFORM_OPS") String subDeptCode) {
        List<DeskAssignmentConfig> configs = configService.listConfigsForUser(subDeptCode);
        return CommonResponse.success(configs, "Fetched desk assignment configurations");
    }

    @DeleteMapping("/desk/{deskId}")
    public ResponseEntity<CommonResponse<Void>> deleteConfig(@PathVariable String deskId,
                                                             @RequestHeader(value = "x-user-id", required = false) String headerUserId,
                                                             Principal principal) {
        ProcessingResult<DeskConfigDeleteContext> result = deleteWorkflow.process(new DeskConfigDeleteRequest(deskId, resolveActorId(headerUserId, principal)));
        if (result.decision() == ChainDecision.STOP) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(CommonResponse.error(result.state().getValidationError()));
        }
        return ResponseEntity.ok(CommonResponse.success("Desk assignment configuration soft deleted"));
    }


}
