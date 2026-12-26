package com.eventstorming.modeling.application;

import java.util.UUID;

/** Utilisateur authentifié à l'origine de la requête. */
public record CurrentUser(UUID id, String name) {
}
