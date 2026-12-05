package com.indigo.event.consumer;

import com.indigo.adapters.context.RoomActivationContext;
import com.indigo.model.event.EventEnvelope;
import com.indigo.model.event.FlightRoomActivatedEvent;
import com.indigo.util.EventConsumerHandler;
import com.indigo.workflow.EventWorkFlowProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightRoomEventConsumer {

    private final EventConsumerHandler eventConsumerHandler;
    private final EventWorkFlowProcessor<FlightRoomActivatedEvent, RoomActivationContext> eventWorkFlowProcessor;

    @KafkaListener(topics = "${converse.kafka.topics.room-active}")
    public void handleRoomActive(@Payload EventEnvelope<?> eventEnvelope, Acknowledgment acknowledgment) {
        eventConsumerHandler.handle(eventEnvelope, acknowledgment, FlightRoomActivatedEvent.class, event -> {
            log.info("Processing room-active event for flightId={}", event.getId());
            eventWorkFlowProcessor.process(event);
        });
    }
}
