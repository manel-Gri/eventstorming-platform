package com.eventstorming.modeling.domain;

import java.util.UUID;

/** Lien orienté entre deux éléments du board. */
public record Link(UUID id, UUID sourceId, UUID targetId) {
}
