package com.eventstorming.modeling.domain;

/** Types de sticky notes colorées. */
public enum NoteType {
    EVENT(ElementKind.EVENT),
    COMMAND(ElementKind.COMMAND),
    AGGREGATE(ElementKind.AGGREGATE),
    POLICY(ElementKind.POLICY),
    READ_MODEL(ElementKind.READ_MODEL);

    private final ElementKind kind;

    NoteType(ElementKind kind) {
        this.kind = kind;
    }

    public ElementKind kind() {
        return kind;
    }
}
