package com.eventstorming.collaboration.domain;

import static com.eventstorming.collaboration.domain.ElementKind.*;
import static com.eventstorming.collaboration.domain.ValidationStatus.*;

import com.eventstorming.collaboration.domain.Board.Edge;
import com.eventstorming.collaboration.domain.Board.Element;
import com.eventstorming.collaboration.domain.ValidationReport.Issue;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Règles de cohérence de l'Event Storming :
 * <ul>
 *   <li>un Event provient d'une Command, directement ou via un Aggregate / système externe ;</li>
 *   <li>un Event est produit par un Aggregate (ou un système externe) ;</li>
 *   <li>une Command est déclenchée par un Actor ou une Policy ;</li>
 *   <li>une Command aboutit à au moins un Event ;</li>
 *   <li>une Policy et un Read Model réagissent à un Event.</li>
 * </ul>
 */
public final class EventStormingValidator {

    private EventStormingValidator() {
    }

    public static ValidationReport validate(UUID workshopId, Board board, Instant now) {
        Graph graph = new Graph(board);
        List<Issue> issues = new ArrayList<>();
        for (Element element : board.elements()) {
            switch (element.kind()) {
                case EVENT -> checkEvent(element, graph, issues);
                case COMMAND -> checkCommand(element, graph, issues);
                case POLICY, READ_MODEL -> {
                    if (!graph.hasSource(element, EVENT)) {
                        issues.add(issue(MISSING_EVENT, element, "ne réagit à aucun Event."));
                    }
                }
                case ACTOR, SYSTEM, AGGREGATE -> { }
            }
        }
        return ValidationReport.of(workshopId, issues, now);
    }

    private static void checkEvent(Element event, Graph graph, List<Issue> issues) {
        boolean hasCommand = graph.hasSource(event, COMMAND)
                || graph.sources(event).stream().anyMatch(producer -> graph.hasSource(producer, COMMAND));
        if (!hasCommand) {
            issues.add(issue(MISSING_COMMAND, event, "n'a pas de Command en amont."));
        }
        if (!graph.hasSource(event, AGGREGATE, SYSTEM)) {
            issues.add(issue(MISSING_AGGREGATE, event, "n'est rattaché à aucun Aggregate."));
        }
    }

    private static void checkCommand(Element command, Graph graph, List<Issue> issues) {
        if (!graph.hasSource(command, ACTOR, POLICY)) {
            issues.add(issue(MISSING_ACTOR, command, "n'est déclenchée par aucun Actor ni aucune Policy."));
        }
        boolean hasEvent = graph.hasTarget(command, EVENT)
                || graph.targets(command).stream().anyMatch(handler -> graph.hasTarget(handler, EVENT));
        if (!hasEvent) {
            issues.add(issue(MISSING_EVENT, command, "n'aboutit à aucun Event."));
        }
    }

    private static Issue issue(ValidationStatus code, Element element, String problem) {
        return new Issue(code, element.id(), element.label(), "« " + element.label() + " » " + problem);
    }

    /** Index des voisins, pour ne pas reparcourir tous les liens à chaque règle. */
    private static final class Graph {

        private final Map<UUID, List<Element>> sources = new HashMap<>();
        private final Map<UUID, List<Element>> targets = new HashMap<>();

        Graph(Board board) {
            Map<UUID, Element> byId = new HashMap<>();
            board.elements().forEach(element -> byId.put(element.id(), element));
            for (Edge link : board.links()) {
                Element source = byId.get(link.sourceId());
                Element target = byId.get(link.targetId());
                if (source != null && target != null) {
                    sources.computeIfAbsent(target.id(), id -> new ArrayList<>()).add(source);
                    targets.computeIfAbsent(source.id(), id -> new ArrayList<>()).add(target);
                }
            }
        }

        List<Element> sources(Element element) {
            return sources.getOrDefault(element.id(), List.of());
        }

        List<Element> targets(Element element) {
            return targets.getOrDefault(element.id(), List.of());
        }

        boolean hasSource(Element element, ElementKind first, ElementKind... others) {
            return containsKind(sources(element), EnumSet.of(first, others));
        }

        boolean hasTarget(Element element, ElementKind kind) {
            return containsKind(targets(element), EnumSet.of(kind));
        }

        private static boolean containsKind(List<Element> elements, Set<ElementKind> kinds) {
            return elements.stream().anyMatch(element -> kinds.contains(element.kind()));
        }
    }
}
