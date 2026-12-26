package com.eventstorming.modeling.domain;

import java.util.UUID;

/** Élément posé sur le board : Actor, système externe ou sticky note. */
public sealed interface BoardElement permits Actor, ExternalSystem, StickyNote {

    UUID id();

    String label();

    Position position();

    ElementKind kind();

    BoardElement renamed(String label);

    BoardElement movedTo(Position position);

    /** Reconstruit le bon type d'élément à partir de son état persisté. */
    static BoardElement of(UUID id, ElementKind kind, String label, Position position) {
        return switch (kind) {
            case ACTOR -> new Actor(id, label, position);
            case SYSTEM -> new ExternalSystem(id, label, position);
            default -> new StickyNote(id, NoteType.valueOf(kind.name()), label, position);
        };
    }
}
