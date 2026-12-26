package com.eventstorming.modeling.application.port;

import java.util.function.Supplier;

/** Exécute un cas d'utilisation dans une transaction. */
public interface UnitOfWork {

    <T> T execute(Supplier<T> action);
}
