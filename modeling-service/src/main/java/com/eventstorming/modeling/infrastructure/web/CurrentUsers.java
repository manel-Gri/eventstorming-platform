package com.eventstorming.modeling.infrastructure.web;

import com.eventstorming.modeling.application.CurrentUser;
import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;

final class CurrentUsers {

    private CurrentUsers() {
    }

    static CurrentUser from(Jwt jwt) {
        return new CurrentUser(UUID.fromString(jwt.getSubject()), jwt.getClaimAsString("name"));
    }
}
