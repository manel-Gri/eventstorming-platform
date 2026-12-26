package com.eventstorming.modeling.domain;

import static com.eventstorming.modeling.domain.ElementKind.*;

import java.util.Map;
import java.util.Set;

/**
 * Grammaire de l'Event Storming : quels éléments peuvent être reliés, et dans quel sens.
 *
 * <p>COMMAND → EVENT est accepté volontairement : pendant un atelier on place souvent l'Event avant
 * d'avoir trouvé l'Aggregate. C'est la validation du Collaboration Service qui signale l'oubli.
 */
public final class LinkRules {

    private static final Map<ElementKind, Set<ElementKind>> ALLOWED = Map.of(
            ACTOR, Set.of(COMMAND),
            COMMAND, Set.of(AGGREGATE, SYSTEM, EVENT),
            AGGREGATE, Set.of(EVENT),
            SYSTEM, Set.of(EVENT),
            EVENT, Set.of(POLICY, READ_MODEL),
            POLICY, Set.of(COMMAND),
            READ_MODEL, Set.of(ACTOR));

    private LinkRules() {
    }

    public static boolean allows(ElementKind source, ElementKind target) {
        return ALLOWED.getOrDefault(source, Set.of()).contains(target);
    }
}
