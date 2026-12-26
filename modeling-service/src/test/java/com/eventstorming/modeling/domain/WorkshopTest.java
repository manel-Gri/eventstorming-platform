package com.eventstorming.modeling.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eventstorming.modeling.domain.BusinessException.Kind;
import com.eventstorming.modeling.domain.DomainEvent.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class WorkshopTest {

    private final UUID owner = UUID.randomUUID();
    private final Workshop workshop = Workshop.create("E-Commerce EventStorming", null, owner, Instant.EPOCH);

    @Test
    void theCreatorIsAMember() {
        workshop.requireMember(owner);
        assertKind(Kind.FORBIDDEN, () -> workshop.requireMember(UUID.randomUUID()));
    }

    @Test
    void buildsTheDemoFlowAndRaisesOneEventPerChange() {
        Actor customer = workshop.addActor("Customer", Position.ORIGIN);
        StickyNote command = workshop.addNote(NoteType.COMMAND, "PlaceOrder", Position.ORIGIN);
        StickyNote event = workshop.addNote(NoteType.EVENT, "OrderPlaced", Position.ORIGIN);
        workshop.link(customer.id(), command.id());
        workshop.link(command.id(), event.id());

        List<String> types = workshop.pullEvents().stream().map(e -> e.getClass().getSimpleName()).toList();
        assertEquals(List.of("WorkshopCreated", "ActorAdded", "StickyNoteAdded", "StickyNoteAdded",
                "LinkCreated", "LinkCreated"), types);
        assertTrue(workshop.pullEvents().isEmpty());
    }

    @Test
    void refusesLinksThatBreakTheEventStormingGrammar() {
        Actor customer = workshop.addActor("Customer", Position.ORIGIN);
        StickyNote event = workshop.addNote(NoteType.EVENT, "OrderPlaced", Position.ORIGIN);
        assertKind(Kind.RULE_VIOLATION, () -> workshop.link(customer.id(), event.id()));
        assertKind(Kind.RULE_VIOLATION, () -> workshop.link(event.id(), event.id()));
    }

    @Test
    void refusesDuplicateLinks() {
        StickyNote command = workshop.addNote(NoteType.COMMAND, "PlaceOrder", Position.ORIGIN);
        StickyNote event = workshop.addNote(NoteType.EVENT, "OrderPlaced", Position.ORIGIN);
        workshop.link(command.id(), event.id());
        assertKind(Kind.CONFLICT, () -> workshop.link(command.id(), event.id()));
    }

    @Test
    void removingAnElementRemovesItsLinks() {
        StickyNote command = workshop.addNote(NoteType.COMMAND, "PlaceOrder", Position.ORIGIN);
        StickyNote event = workshop.addNote(NoteType.EVENT, "OrderPlaced", Position.ORIGIN);
        workshop.link(command.id(), event.id());
        workshop.pullEvents();

        workshop.removeElement(command.id());

        assertTrue(workshop.links().isEmpty());
        assertEquals(1, workshop.elements().size());
        List<DomainEvent> events = workshop.pullEvents();
        assertInstanceOf(LinkRemoved.class, events.get(0));
        assertInstanceOf(ElementRemoved.class, events.get(1));
    }

    @Test
    void renamingToTheSameTextRaisesNothing() {
        StickyNote note = workshop.addNote(NoteType.EVENT, "OrderPlaced", Position.ORIGIN);
        workshop.pullEvents();
        workshop.renameElement(note.id(), " OrderPlaced ");
        assertTrue(workshop.pullEvents().isEmpty());
    }

    @Test
    void refusesBlankOrTooLongLabels() {
        assertKind(Kind.RULE_VIOLATION, () -> workshop.addActor("  ", Position.ORIGIN));
        assertKind(Kind.RULE_VIOLATION, () -> workshop.addActor("a".repeat(121), Position.ORIGIN));
    }

    @Test
    void refusesUnknownElementsAndDuplicateMembers() {
        assertKind(Kind.NOT_FOUND, () -> workshop.removeElement(UUID.randomUUID()));
        assertKind(Kind.CONFLICT, () -> workshop.addMember(owner));
    }

    private static void assertKind(Kind expected, Runnable action) {
        assertEquals(expected, assertThrows(BusinessException.class, action::run).kind());
    }
}
