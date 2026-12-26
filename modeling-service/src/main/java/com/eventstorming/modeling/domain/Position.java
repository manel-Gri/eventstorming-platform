package com.eventstorming.modeling.domain;

/** Position d'un élément sur le board (value object). */
public record Position(double x, double y) {

    public static final Position ORIGIN = new Position(0, 0);

    public Position {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw BusinessException.ruleViolation("La position doit être composée de nombres finis.");
        }
    }
}
