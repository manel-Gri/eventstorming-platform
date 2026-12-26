package com.eventstorming.collaboration.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Copie locale du board, reconstruite à partir des événements Kafka.
 * Elle permet de valider le modèle sans interroger l'autre service. Immuable.
 */
public record Board(List<Element> elements, List<Edge> links) {

    public record Element(UUID id, ElementKind kind, String label) {
    }

    public record Edge(UUID id, UUID sourceId, UUID targetId) {
    }

    public static final Board EMPTY = new Board(List.of(), List.of());

    public Board {
        elements = List.copyOf(elements);
        links = List.copyOf(links);
    }

    public Board apply(WorkshopEvent event) {
        return switch (event.type()) {
            case "ActorAdded", "SystemAdded", "StickyNoteAdded", "ElementRenamed" -> withElement(
                    new Element(event.uuid("elementId"), event.elementKind(), event.text("label")));
            case "ElementRemoved" -> withoutElement(event.uuid("elementId"));
            case "LinkCreated" -> withLink(
                    new Edge(event.uuid("linkId"), event.uuid("sourceId"), event.uuid("targetId")));
            case "LinkRemoved" -> withoutLink(event.uuid("linkId"));
            default -> this;
        };
    }

    private Board withElement(Element element) {
        List<Element> updated = new ArrayList<>(elements);
        updated.replaceAll(current -> current.id().equals(element.id()) ? element : current);
        if (!updated.contains(element)) {
            updated.add(element);
        }
        return new Board(updated, links);
    }

    private Board withoutElement(UUID elementId) {
        return new Board(
                elements.stream().filter(element -> !element.id().equals(elementId)).toList(),
                links.stream()
                        .filter(link -> !link.sourceId().equals(elementId) && !link.targetId().equals(elementId))
                        .toList());
    }

    private Board withLink(Edge link) {
        List<Edge> updated = new ArrayList<>(withoutLink(link.id()).links());
        updated.add(link);
        return new Board(elements, updated);
    }

    private Board withoutLink(UUID linkId) {
        return new Board(elements, links.stream().filter(link -> !link.id().equals(linkId)).toList());
    }
}
