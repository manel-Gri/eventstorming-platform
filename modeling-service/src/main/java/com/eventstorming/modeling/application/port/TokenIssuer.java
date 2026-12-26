package com.eventstorming.modeling.application.port;

import com.eventstorming.modeling.domain.User;
import java.time.Instant;

public interface TokenIssuer {

    record Token(String value, Instant expiresAt) {
    }

    Token issue(User user);
}
