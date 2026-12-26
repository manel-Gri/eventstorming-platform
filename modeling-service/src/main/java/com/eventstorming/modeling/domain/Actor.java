package com.eventstorming.modeling.domain;

import java.util.UUID;

public record Actor(UUID id, String label, Position position) implements BoardElement {

    public Actor {
        label = Label.require(label, "name");
    }

    @Override
    public ElementKind kind() {
        return ElementKind.ACTOR;
    }

    @Override
    public Actor renamed(String label) {
        return new Actor(id, label, position);
    }

    @Override
    public Actor movedTo(Position position) {
        return new Actor(id, label, position);
    }
}
