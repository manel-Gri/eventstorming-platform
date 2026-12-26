package com.eventstorming.collaboration.domain;

import java.time.Instant;
import java.util.UUID;

/** Une ligne de l'historique du workshop. L'identifiant est celui de l'événement d'origine. */
public record ActivityLog(UUID id, UUID workshopId, String type, UUID userId, String userName,
                          String summary, Instant occurredAt) {

    public static ActivityLog from(WorkshopEvent event) {
        return new ActivityLog(event.eventId(), event.workshopId(), event.type(), event.userId(), event.userName(),
                summarize(event), event.occurredAt());
    }

    private static String summarize(WorkshopEvent event) {
        return switch (event.type()) {
            case "WorkshopCreated" -> "a créé le workshop « " + event.text("name") + " »";
            case "MemberAdded" -> "a ajouté un membre";
            case "ActorAdded", "SystemAdded", "StickyNoteAdded" -> "a ajouté " + describe(event);
            case "ElementRenamed" -> "a renommé « " + event.text("previousLabel") + " » en « "
                    + event.text("label") + " »";
            case "ElementMoved" -> "a déplacé " + describe(event);
            case "ElementRemoved" -> "a supprimé " + describe(event);
            case "LinkCreated" -> "a relié « " + event.text("sourceLabel") + " » à « "
                    + event.text("targetLabel") + " »";
            case "LinkRemoved" -> "a supprimé le lien entre « " + event.text("sourceLabel") + " » et « "
                    + event.text("targetLabel") + " »";
            default -> "a effectué l'action " + event.type();
        };
    }

    private static String describe(WorkshopEvent event) {
        String kind = switch (event.elementKind()) {
            case ACTOR -> "l'Actor";
            case SYSTEM -> "le système externe";
            case EVENT -> "l'Event";
            case COMMAND -> "la Command";
            case AGGREGATE -> "l'Aggregate";
            case POLICY -> "la Policy";
            case READ_MODEL -> "le Read Model";
        };
        return kind + " « " + event.text("label") + " »";
    }
}
