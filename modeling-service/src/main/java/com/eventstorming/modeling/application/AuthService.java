package com.eventstorming.modeling.application;

import com.eventstorming.modeling.application.port.PasswordHasher;
import com.eventstorming.modeling.application.port.TokenIssuer;
import com.eventstorming.modeling.application.port.UserRepository;
import com.eventstorming.modeling.domain.BusinessException;
import com.eventstorming.modeling.domain.User;
import java.time.Clock;
import java.util.UUID;

public class AuthService {

    public record Session(TokenIssuer.Token token, User user) {
    }

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final TokenIssuer tokens;
    private final Clock clock;
    private final String unknownUserHash;

    public AuthService(UserRepository users, PasswordHasher hasher, TokenIssuer tokens, Clock clock) {
        this.users = users;
        this.hasher = hasher;
        this.tokens = tokens;
        this.clock = clock;
        this.unknownUserHash = hasher.hash(UUID.randomUUID().toString());
    }

    public Session register(String name, String email, String rawPassword) {
        User user = new User(UUID.randomUUID(), name, email, hasher.hash(rawPassword), clock.instant());
        if (!users.insert(user)) {
            throw BusinessException.conflict("Un compte existe déjà avec cet email.");
        }
        return new Session(tokens.issue(user), user);
    }

    public Session login(String email, String rawPassword) {
        User user = users.findByEmail(User.normalizeEmail(email)).orElse(null);
        // Le hash est toujours vérifié : le temps de réponse ne révèle pas si l'email existe.
        boolean valid = hasher.matches(rawPassword, user == null ? unknownUserHash : user.passwordHash());
        if (user == null || !valid) {
            throw BusinessException.unauthenticated("Email ou mot de passe incorrect.");
        }
        return new Session(tokens.issue(user), user);
    }
}
