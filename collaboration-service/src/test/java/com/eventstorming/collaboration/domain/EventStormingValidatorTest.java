package com.eventstorming.collaboration.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eventstorming.collaboration.domain.Board.Edge;
import com.eventstorming.collaboration.domain.Board.Element;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EventStormingValidatorTest {

    private final List<Element> elements = new ArrayList<>();
    private final List<Edge> links = new ArrayList<>();

    @Test
    void anEmptyBoardIsValid() {
        assertEquals(List.of(ValidationStatus.OK), codes());
    }

    @Test
    void theDemoScenarioReportsAMissingAggregate() {
        link(add(ElementKind.ACTOR), link(add(ElementKind.COMMAND), add(ElementKind.EVENT)));
        assertEquals(List.of(ValidationStatus.MISSING_AGGREGATE), codes());
    }

    @Test
    void aCompleteFlowIsValid() {
        UUID event = add(ElementKind.EVENT);
        link(add(ElementKind.ACTOR), link(add(ElementKind.COMMAND), link(add(ElementKind.AGGREGATE), event)));
        link(event, add(ElementKind.READ_MODEL));
        UUID nextEvent = add(ElementKind.EVENT);
        UUID nextCommand = link(add(ElementKind.COMMAND), link(add(ElementKind.SYSTEM), nextEvent));
        link(event, link(add(ElementKind.POLICY), nextCommand));
        assertEquals(List.of(ValidationStatus.OK), codes());
    }

    @Test
    void anIsolatedEventLacksBothCommandAndAggregate() {
        add(ElementKind.EVENT);
        assertEquals(List.of(ValidationStatus.MISSING_COMMAND, ValidationStatus.MISSING_AGGREGATE), codes());
    }

    @Test
    void anIsolatedCommandLacksActorAndEvent() {
        add(ElementKind.COMMAND);
        assertEquals(List.of(ValidationStatus.MISSING_ACTOR, ValidationStatus.MISSING_EVENT), codes());
    }

    @Test
    void theGlobalStatusIsTheMostImportantIssue() {
        add(ElementKind.POLICY);
        add(ElementKind.EVENT);
        assertEquals(ValidationStatus.MISSING_COMMAND, validate().status());
    }

    @Test
    void plantUmlNeutralizesUserText() {
        elements.add(new Element(UUID.randomUUID(), ElementKind.EVENT, "A\"\n!include x"));
        String uml = PlantUmlRenderer.render("Demo\n@enduml", new Board(elements, links));
        assertTrue(uml.contains("rectangle \"A' !include x\" as n1 <<event>>"));
        assertTrue(uml.contains("title Demo @enduml\n"));
    }

    private ValidationReport validate() {
        return EventStormingValidator.validate(UUID.randomUUID(), new Board(elements, links), Instant.EPOCH);
    }

    private List<ValidationStatus> codes() {
        ValidationReport report = validate();
        return report.issues().isEmpty()
                ? List.of(report.status())
                : report.issues().stream().map(ValidationReport.Issue::code).toList();
    }

    private UUID add(ElementKind kind) {
        Element element = new Element(UUID.randomUUID(), kind, kind.name());
        elements.add(element);
        return element.id();
    }

    private UUID link(UUID source, UUID target) {
        links.add(new Edge(UUID.randomUUID(), source, target));
        return source;
    }
}
