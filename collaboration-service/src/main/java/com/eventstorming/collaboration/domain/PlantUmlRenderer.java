package com.eventstorming.collaboration.domain;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Dessine le board en PlantUML avec les couleurs habituelles de l'Event Storming. */
public final class PlantUmlRenderer {

    private static final Map<ElementKind, String> COLORS = Map.of(
            ElementKind.ACTOR, "#FFF4B0",
            ElementKind.SYSTEM, "#F9B9CF",
            ElementKind.EVENT, "#FFA54C",
            ElementKind.COMMAND, "#8CC4F5",
            ElementKind.AGGREGATE, "#FFDF4D",
            ElementKind.POLICY, "#CDB2EE",
            ElementKind.READ_MODEL, "#A4DB9C");

    private PlantUmlRenderer() {
    }

    public static String render(String title, Board board) {
        StringBuilder out = new StringBuilder("@startuml\n")
                .append("left to right direction\n")
                .append("title ").append(clean(title)).append("\n\n");
        Map<UUID, String> aliases = new HashMap<>();
        for (Board.Element element : board.elements()) {
            String alias = "n" + (aliases.size() + 1);
            aliases.put(element.id(), alias);
            out.append(element.kind() == ElementKind.ACTOR ? "actor" : "rectangle")
                    .append(" \"").append(clean(element.label())).append("\" as ").append(alias)
                    .append(" <<").append(element.kind().name().toLowerCase()).append(">> ")
                    .append(COLORS.get(element.kind())).append('\n');
        }
        out.append('\n');
        for (Board.Edge link : board.links()) {
            out.append(aliases.get(link.sourceId())).append(" --> ").append(aliases.get(link.targetId())).append('\n');
        }
        return out.append("@enduml\n").toString();
    }

    /** Un texte saisi par l'utilisateur ne doit pas pouvoir casser ni étendre la syntaxe PlantUML. */
    private static String clean(String text) {
        return text.replaceAll("[\\r\\n]+", " ").replace("\"", "'").replace("\\", "/").replace("<", "‹").replace(">", "›");
    }
}
