package com.eventstorming.modeling.application;

import com.eventstorming.modeling.domain.BoardElement;
import com.eventstorming.modeling.domain.DomainEvent;
import com.eventstorming.modeling.domain.DomainEvent.*;
import com.eventstorming.modeling.domain.Link;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Traduit le langage interne du domaine vers le contrat public échangé entre services. */
final class IntegrationEventMapper {

    private IntegrationEventMapper() {
    }

    static IntegrationEvent toIntegrationEvent(DomainEvent event, UUID workshopId, CurrentUser user, Instant now) {
        return new IntegrationEvent(UUID.randomUUID(), event.getClass().getSimpleName(), workshopId, now,
                user.id(), user.name(), payload(event));
    }

    private static Map<String, String> payload(DomainEvent event) {
        return switch (event) {
            case WorkshopCreated e -> Map.of("name", e.name());
            case MemberAdded e -> Map.of("userId", e.userId().toString());
            case ActorAdded e -> element(e.actor());
            case SystemAdded e -> element(e.system());
            case StickyNoteAdded e -> element(e.note());
            case ElementRenamed e -> {
                Map<String, String> payload = element(e.element());
                payload.put("previousLabel", e.previousLabel());
                yield payload;
            }
            case ElementMoved e -> element(e.element());
            case ElementRemoved e -> element(e.element());
            case LinkCreated e -> link(e.link(), e.source(), e.target());
            case LinkRemoved e -> link(e.link(), e.source(), e.target());
        };
    }

    private static Map<String, String> element(BoardElement element) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("elementId", element.id().toString());
        payload.put("kind", element.kind().name());
        payload.put("label", element.label());
        return payload;
    }

    private static Map<String, String> link(Link link, BoardElement source, BoardElement target) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("linkId", link.id().toString());
        payload.put("sourceId", source.id().toString());
        payload.put("sourceLabel", source.label());
        payload.put("targetId", target.id().toString());
        payload.put("targetLabel", target.label());
        return payload;
    }
}
