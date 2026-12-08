package com.indigo.adapters;

import com.indigo.adapters.context.DeskConfigDeleteContext;
import com.indigo.design.adapter.Adapter;
import com.indigo.design.context.ApiContext;
import com.indigo.dto.DeskConfigDeleteRequest;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public final class DeskConfigDeleteAdapter implements Adapter<DeskConfigDeleteRequest, ApiContext<DeskConfigDeleteContext>> {
    @Override
    public ApiContext<DeskConfigDeleteContext> adapt(DeskConfigDeleteRequest request) {
        Objects.requireNonNull(request, "Delete request is required");
        return new ApiContext<>(DeskConfigDeleteContext.builder()
                .deskId(request.getDeskId())
                .actorId(request.getActorId())
                .build());
    }
}
