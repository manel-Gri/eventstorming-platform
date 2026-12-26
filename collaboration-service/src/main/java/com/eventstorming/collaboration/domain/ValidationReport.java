package com.eventstorming.collaboration.domain;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Rapport de validation d'un workshop. Le statut global est celui du problème le plus prioritaire. */
public record ValidationReport(UUID workshopId, ValidationStatus status, List<Issue> issues, Instant validatedAt) {

    public record Issue(ValidationStatus code, UUID elementId, String elementLabel, String message) {
    }

    static ValidationReport of(UUID workshopId, List<Issue> issues, Instant now) {
        List<Issue> sorted = issues.stream().sorted(Comparator.comparing(Issue::code)).toList();
        ValidationStatus status = sorted.isEmpty() ? ValidationStatus.OK : sorted.getFirst().code();
        return new ValidationReport(workshopId, status, sorted, now);
    }
}
