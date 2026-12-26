package com.eventstorming.modeling.application.port;

import com.eventstorming.modeling.domain.User;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findByEmail(String email);

    List<User> findAllById(Collection<UUID> ids);

    /** @return false si l'email est déjà utilisé */
    boolean insert(User user);
}
