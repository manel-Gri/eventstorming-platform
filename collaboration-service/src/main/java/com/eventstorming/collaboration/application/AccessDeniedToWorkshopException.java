package com.eventstorming.collaboration.application;

/** L'utilisateur n'est pas membre du workshop demandé. */
public class AccessDeniedToWorkshopException extends RuntimeException {

    public AccessDeniedToWorkshopException() {
        super("Vous n'êtes pas membre de ce workshop.");
    }
}
