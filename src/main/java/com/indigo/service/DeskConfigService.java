package com.indigo.service;

import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.repository.DeskAssignmentConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeskConfigService {

    private static final String PLATFORM_OPS_CODE = "PLATFORM_OPS";
    private final DeskAssignmentConfigRepository repository;

    public Optional<DeskAssignmentConfig> getConfigByDeskId(String deskId) {
        return repository.findByDeskIdAndIsDeletedFalse(deskId);
    }


    public List<DeskAssignmentConfig> listConfigsForUser(String subDeptCode) {
        if (PLATFORM_OPS_CODE.equalsIgnoreCase(subDeptCode)) {
            return repository.findByIsDeletedFalse();
        }
        return repository.findBySubDepartmentIdAndIsDeletedFalse(subDeptCode);
    }

}
