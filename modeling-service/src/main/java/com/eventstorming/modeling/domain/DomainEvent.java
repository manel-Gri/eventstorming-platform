package com.eventstorming.modeling.domain;

import java.util.UUID;

/** Faits métier émis par l'agrégat {@link Workshop}. */
public sealed interface DomainEvent {

    record WorkshopCreated(String name) implements DomainEvent {
    }

    record MemberAdded(UUID userId) implements DomainEvent {
    }

    record ActorAdded(Actor actor) implements DomainEvent {
    }

    record SystemAdded(ExternalSystem system) implements DomainEvent {
    }

    record StickyNoteAdded(StickyNote note) implements DomainEvent {
    }

    record ElementRenamed(BoardElement element, String previousLabel) implements DomainEvent {
    }

    record ElementMoved(BoardElement element) implements DomainEvent {
    }

    record ElementRemoved(BoardElement element) implements DomainEvent {
    }

    record LinkCreated(Link link, BoardElement source, BoardElement target) implements DomainEvent {
    }

    record LinkRemoved(Link link, BoardElement source, BoardElement target) implements DomainEvent {
    }
}
