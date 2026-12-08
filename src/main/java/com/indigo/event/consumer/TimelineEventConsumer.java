package com.indigo.event.consumer;

import com.indigo.mapper.TimelineEventMapper;
import com.indigo.adapters.context.TimelineContext;
import com.indigo.model.event.EventEnvelope;
import com.indigo.model.event.TimelineEventPayload;
import com.indigo.model.event.TimelineUpdateEvent;
import com.indigo.util.EventConsumerHandler;
import com.indigo.workflow.event.EventWorkFlowProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimelineEventConsumer {

    private final EventConsumerHandler eventConsumerHandler;
    private final TimelineEventMapper timelineEventMapper;
    private final EventWorkFlowProcessor<TimelineUpdateEvent, TimelineContext> timelineProcessor;

    @KafkaListener(topics = "${converse.kafka.topics.timeline}")
    public void handleTimelineUpdate(@Payload EventEnvelope<?> envelope, Acknowledgment acknowledgment) {
        eventConsumerHandler.handle(envelope, acknowledgment, TimelineEventPayload.class,
                payload -> processTimeline(envelope, payload));
    }

    private void processTimeline(EventEnvelope<?> envelope, TimelineEventPayload payload) {
        String eventType = envelope.getMetadata() != null ? envelope.getMetadata().getEventType() : null;
        if (eventType == null) {
            log.warn("Skipping timeline event for flightId={} due to missing eventType", payload.getId());
            return;
        }
        timelineEventMapper.map(eventType, payload).ifPresentOrElse(
                event -> {
                    log.info("Processing timeline event for flightId={}, reason={}", event.getFlightId(), event.getUpdateReason());
                    timelineProcessor.process(event);
                },
                () -> log.debug("Ignoring timeline event for flightId={}, eventType={}", payload.getId(), eventType));
    }
}
