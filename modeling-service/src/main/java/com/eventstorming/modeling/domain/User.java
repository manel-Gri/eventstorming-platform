package com.eventstorming.modeling.domain;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

public record User(UUID id, String name, String email, String passwordHash, Instant createdAt) {

    public User {
        name = Label.require(name, "name");
        email = normalizeEmail(email);
    }

    public static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
