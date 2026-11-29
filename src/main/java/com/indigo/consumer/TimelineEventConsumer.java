package com.indigo.consumer;

import com.indigo.mapper.TimelineEventMapper;
import com.indigo.model.context.TimelineContext;
import com.indigo.model.event.EventEnvelope;
import com.indigo.model.event.TimelineEventPayload;
import com.indigo.model.event.TimelineUpdateEvent;
import com.indigo.util.EventConsumerHandler;
import com.indigo.workflow.EventWorkFlowProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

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
        String eventType = envelope.getMetadata().getEventType();
        timelineEventMapper.map(eventType, payload).ifPresent(timelineProcessor::process);
    }
}
