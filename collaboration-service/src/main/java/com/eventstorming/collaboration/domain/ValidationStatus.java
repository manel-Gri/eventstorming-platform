package com.eventstorming.collaboration.domain;

/** Résultat d'une validation. L'ordre de déclaration est l'ordre de priorité à l'affichage. */
public enum ValidationStatus {
    MISSING_COMMAND,
    MISSING_AGGREGATE,
    MISSING_ACTOR,
    MISSING_EVENT,
    OK
}
