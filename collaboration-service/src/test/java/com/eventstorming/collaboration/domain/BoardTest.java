package com.eventstorming.collaboration.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BoardTest {

    private final UUID commandId = UUID.randomUUID();
    private final UUID eventId = UUID.randomUUID();
    private final UUID linkId = UUID.randomUUID();

    private final Board board = Board.EMPTY
            .apply(event("StickyNoteAdded", element(commandId, "COMMAND", "PlaceOrder")))
            .apply(event("StickyNoteAdded", element(eventId, "EVENT", "OrderPlaced")))
            .apply(event("LinkCreated", Map.of("linkId", linkId.toString(),
                    "sourceId", commandId.toString(), "targetId", eventId.toString())));

    @Test
    void isRebuiltFromEvents() {
        assertEquals(2, board.elements().size());
        assertEquals(1, board.links().size());
    }

    @Test
    void renamingReplacesTheElement() {
        Board renamed = board.apply(event("ElementRenamed", element(eventId, "EVENT", "OrderAccepted")));
        assertEquals(2, renamed.elements().size());
        assertEquals("OrderAccepted", renamed.elements().get(1).label());
    }

    @Test
    void removingAnElementRemovesItsLinks() {
        Board updated = board.apply(event("ElementRemoved", element(eventId, "EVENT", "OrderPlaced")));
        assertEquals(1, updated.elements().size());
        assertTrue(updated.links().isEmpty());
    }

    @Test
    void unknownEventsAreIgnored() {
        assertEquals(board, board.apply(event("SomethingNew", Map.of())));
    }

    private static Map<String, String> element(UUID id, String kind, String label) {
        return Map.of("elementId", id.toString(), "kind", kind, "label", label);
    }

    private static WorkshopEvent event(String type, Map<String, String> payload) {
        return new WorkshopEvent(UUID.randomUUID(), type, UUID.randomUUID(), Instant.EPOCH, UUID.randomUUID(),
                "Alice", payload);
    }
}
