package com.eventstorming.modeling.domain;

/** Règle commune à tous les textes courts du board. */
final class Label {

    static final int MAX_LENGTH = 120;

    private Label() {
    }

    static String require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw BusinessException.ruleViolation("Le champ « " + field + " » est obligatoire.");
        }
        String trimmed = value.strip();
        if (trimmed.length() > MAX_LENGTH) {
            throw BusinessException.ruleViolation(
                    "Le champ « " + field + " » ne doit pas dépasser " + MAX_LENGTH + " caractères.");
        }
        return trimmed;
    }
}
