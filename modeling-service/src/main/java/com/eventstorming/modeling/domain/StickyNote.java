package com.eventstorming.modeling.domain;

import java.util.UUID;

public record StickyNote(UUID id, NoteType type, String label, Position position) implements BoardElement {

    public StickyNote {
        label = Label.require(label, "label");
    }

    @Override
    public ElementKind kind() {
        return type.kind();
    }

    @Override
    public StickyNote renamed(String label) {
        return new StickyNote(id, type, label, position);
    }

    @Override
    public StickyNote movedTo(Position position) {
        return new StickyNote(id, type, label, position);
    }
}
