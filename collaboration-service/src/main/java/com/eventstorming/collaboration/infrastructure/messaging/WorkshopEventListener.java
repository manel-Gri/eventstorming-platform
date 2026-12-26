package com.eventstorming.collaboration.infrastructure.messaging;

import com.eventstorming.collaboration.application.ActivityService;
import com.eventstorming.collaboration.domain.WorkshopEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Kafka (pub/sub) : la clé workshopId garantit l'ordre des événements d'un même workshop. */
@Component
public class WorkshopEventListener {

    private final ActivityService activities;
    private final ObjectMapper json;

    public WorkshopEventListener(ActivityService activities, ObjectMapper json) {
        this.activities = activities;
        this.json = json;
    }

    @KafkaListener(topics = MessagingConfig.EVENTS_TOPIC)
    public void onEvent(String message) throws JsonProcessingException {
        activities.record(json.readValue(message, WorkshopEvent.class));
    }
}
