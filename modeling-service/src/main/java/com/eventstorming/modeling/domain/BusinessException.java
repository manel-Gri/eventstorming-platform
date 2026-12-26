package com.eventstorming.modeling.domain;

/** Erreur métier. Le type est traduit en code HTTP par l'adaptateur web, le domaine ignore HTTP. */
public class BusinessException extends RuntimeException {

    public enum Kind { NOT_FOUND, FORBIDDEN, CONFLICT, UNAUTHENTICATED, RULE_VIOLATION }

    private final Kind kind;

    private BusinessException(Kind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public static BusinessException notFound(String message) {
        return new BusinessException(Kind.NOT_FOUND, message);
    }

    public static BusinessException forbidden(String message) {
        return new BusinessException(Kind.FORBIDDEN, message);
    }

    public static BusinessException conflict(String message) {
        return new BusinessException(Kind.CONFLICT, message);
    }

    public static BusinessException unauthenticated(String message) {
        return new BusinessException(Kind.UNAUTHENTICATED, message);
    }

    public static BusinessException ruleViolation(String message) {
        return new BusinessException(Kind.RULE_VIOLATION, message);
    }

    public Kind kind() {
        return kind;
    }
}
