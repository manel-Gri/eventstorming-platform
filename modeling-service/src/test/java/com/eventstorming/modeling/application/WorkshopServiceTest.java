package com.eventstorming.modeling.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eventstorming.modeling.application.port.Outbox;
import com.eventstorming.modeling.application.port.UnitOfWork;
import com.eventstorming.modeling.application.port.UserRepository;
import com.eventstorming.modeling.application.port.WorkshopRepository;
import com.eventstorming.modeling.domain.BusinessException;
import com.eventstorming.modeling.domain.NoteType;
import com.eventstorming.modeling.domain.Position;
import com.eventstorming.modeling.domain.User;
import com.eventstorming.modeling.domain.Workshop;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/** Teste les cas d'utilisation avec des adaptateurs en mémoire, sans Spring ni base de données. */
class WorkshopServiceTest {

    private final User alice = new User(UUID.randomUUID(), "Alice", "alice@example.com", "hash", Instant.EPOCH);
    private final User bob = new User(UUID.randomUUID(), "Bob", "bob@example.com", "hash", Instant.EPOCH);
    private final CurrentUser asAlice = new CurrentUser(alice.id(), alice.name());
    private final CurrentUser asBob = new CurrentUser(bob.id(), bob.name());

    private final RecordingOutbox outbox = new RecordingOutbox();
    private final WorkshopService service = new WorkshopService(new InMemoryWorkshops(),
            new InMemoryUsers(List.of(alice, bob)), outbox, new DirectUnitOfWork(),
            Clock.fixed(Instant.EPOCH, ZoneOffset.UTC));

    private final UUID workshopId = service.create(asAlice, "Demo", "").workshop().id();

    @Test
    void publishesTheContractExpectedByTheCollaborationService() {
        UUID commandId = service.addNote(asAlice, workshopId, NoteType.COMMAND, "PlaceOrder", Position.ORIGIN).id();

        IntegrationEvent event = outbox.events.getLast();
        assertEquals("StickyNoteAdded", event.type());
        assertEquals(workshopId, event.workshopId());
        assertEquals("Alice", event.userName());
        assertEquals(Map.of("elementId", commandId.toString(), "kind", "COMMAND", "label", "PlaceOrder"),
                event.payload());
    }

    @Test
    void strangersCannotReadOrModifyAWorkshop() {
        assertThrows(BusinessException.class, () -> service.get(asBob, workshopId));
        assertThrows(BusinessException.class, () -> service.addActor(asBob, workshopId, "X", Position.ORIGIN));
    }

    @Test
    void anInvitedMemberGetsAccessAndANotification() {
        service.addMember(asAlice, workshopId, "BOB@example.com");

        assertEquals(2, service.get(asBob, workshopId).members().size());
        assertEquals(List.of(bob.id()), outbox.notifications.getLast().recipientIds());
    }

    @Test
    void theExportTaskCarriesASnapshotOfTheBoard() {
        UUID actor = service.addActor(asAlice, workshopId, "Customer", Position.ORIGIN).id();
        UUID command = service.addNote(asAlice, workshopId, NoteType.COMMAND, "PlaceOrder", Position.ORIGIN).id();
        service.link(asAlice, workshopId, actor, command);

        UUID jobId = service.requestExport(asAlice, workshopId, ExportFormat.PLANTUML);

        ExportTask task = outbox.exports.getLast();
        assertEquals(jobId, task.jobId());
        assertEquals(2, task.elements().size());
        assertEquals(1, task.links().size());
    }

    @Test
    void notifyingWithoutOtherMembersIsRefused() {
        assertThrows(BusinessException.class, () -> service.notifyMembers(asAlice, workshopId, "Bonjour"));
        assertTrue(outbox.notifications.isEmpty());
    }

    private static final class DirectUnitOfWork implements UnitOfWork {
        @Override
        public <T> T execute(Supplier<T> action) {
            return action.get();
        }
    }

    private static final class RecordingOutbox implements Outbox {
        final List<IntegrationEvent> events = new ArrayList<>();
        final List<ExportTask> exports = new ArrayList<>();
        final List<NotificationTask> notifications = new ArrayList<>();

        @Override
        public void event(IntegrationEvent event) {
            events.add(event);
        }

        @Override
        public void exportTask(ExportTask task) {
            exports.add(task);
        }

        @Override
        public void notificationTask(NotificationTask task) {
            notifications.add(task);
        }
    }

    private static final class InMemoryWorkshops implements WorkshopRepository {
        private final Map<UUID, Workshop> store = new HashMap<>();

        @Override
        public Optional<Workshop> findById(UUID id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public Optional<Workshop> findByIdForUpdate(UUID id) {
            return findById(id);
        }

        @Override
        public List<WorkshopSummary> findSummariesByMember(UUID userId) {
            return List.of();
        }

        @Override
        public void save(Workshop workshop) {
            store.put(workshop.id(), workshop);
        }
    }

    private record InMemoryUsers(List<User> users) implements UserRepository {
        @Override
        public Optional<User> findByEmail(String email) {
            return users.stream().filter(user -> user.email().equals(email)).findFirst();
        }

        @Override
        public List<User> findAllById(Collection<UUID> ids) {
            return users.stream().filter(user -> ids.contains(user.id())).toList();
        }

        @Override
        public boolean insert(User user) {
            throw new UnsupportedOperationException();
        }
    }
}
