package com.indigo.adapters;

import com.indigo.adapters.context.DeskConfigSaveContext;
import com.indigo.design.adapter.Adapter;
import com.indigo.design.context.ApiContext;
import com.indigo.dto.DeskConfigSaveRequest;
import org.springframework.stereotype.Component;

@Component
public final class DeskConfigSaveAdapter implements Adapter<DeskConfigSaveRequest, ApiContext<DeskConfigSaveContext>> {
    @Override
    public ApiContext<DeskConfigSaveContext> adapt(DeskConfigSaveRequest request) {
        DeskConfigSaveContext context = getContext(request);
        return new ApiContext<>(context);
    }

    private DeskConfigSaveContext getContext(DeskConfigSaveRequest request) {
        return DeskConfigSaveContext.builder()
                .request(request.getConfig())
                .actorId(request.getActorId())
                .build();
    }
}
