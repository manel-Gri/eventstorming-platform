package com.eventstorming.collaboration.application.port;

/** Exécute un cas d'utilisation dans une transaction. */
public interface UnitOfWork {

    void execute(Runnable action);
}
