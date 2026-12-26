package com.eventstorming.modeling.domain;

import java.util.UUID;

public record ExternalSystem(UUID id, String label, Position position) implements BoardElement {

    public ExternalSystem {
        label = Label.require(label, "name");
    }

    @Override
    public ElementKind kind() {
        return ElementKind.SYSTEM;
    }

    @Override
    public ExternalSystem renamed(String label) {
        return new ExternalSystem(id, label, position);
    }

    @Override
    public ExternalSystem movedTo(Position position) {
        return new ExternalSystem(id, label, position);
    }
}
