package com.eventstorming.modeling.application;

import com.eventstorming.modeling.application.port.Outbox;
import com.eventstorming.modeling.application.port.UnitOfWork;
import com.eventstorming.modeling.application.port.UserRepository;
import com.eventstorming.modeling.application.port.WorkshopRepository;
import com.eventstorming.modeling.domain.Actor;
import com.eventstorming.modeling.domain.BoardElement;
import com.eventstorming.modeling.domain.BusinessException;
import com.eventstorming.modeling.domain.ExternalSystem;
import com.eventstorming.modeling.domain.Link;
import com.eventstorming.modeling.domain.NoteType;
import com.eventstorming.modeling.domain.Position;
import com.eventstorming.modeling.domain.StickyNote;
import com.eventstorming.modeling.domain.User;
import com.eventstorming.modeling.domain.Workshop;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

/** Cas d'utilisation du contexte « Workspace & Modeling ». */
public class WorkshopService {

    /** Un workshop avec les comptes de ses membres. */
    public record WorkshopDetails(Workshop workshop, List<User> members) {
    }

    private final WorkshopRepository workshops;
    private final UserRepository users;
    private final Outbox outbox;
    private final UnitOfWork unitOfWork;
    private final Clock clock;

    public WorkshopService(WorkshopRepository workshops, UserRepository users, Outbox outbox,
                           UnitOfWork unitOfWork, Clock clock) {
        this.workshops = workshops;
        this.users = users;
        this.outbox = outbox;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    public WorkshopDetails create(CurrentUser user, String name, String description) {
        return unitOfWork.execute(() -> {
            Workshop workshop = Workshop.create(name, description, user.id(), clock.instant());
            saveAndPublish(workshop, user);
            return details(workshop);
        });
    }

    public List<WorkshopSummary> list(CurrentUser user) {
        return workshops.findSummariesByMember(user.id());
    }

    public WorkshopDetails get(CurrentUser user, UUID workshopId) {
        return unitOfWork.execute(() -> details(requireAccess(workshops.findById(workshopId), user)));
    }

    public WorkshopDetails addMember(CurrentUser user, UUID workshopId, String email) {
        return unitOfWork.execute(() -> {
            Workshop workshop = requireAccess(workshops.findByIdForUpdate(workshopId), user);
            User invited = users.findByEmail(User.normalizeEmail(email))
                    .orElseThrow(() -> BusinessException.notFound("Aucun compte n'existe avec cet email."));
            workshop.addMember(invited.id());
            saveAndPublish(workshop, user);
            outbox.notificationTask(notification(workshop, List.of(invited.id()),
                    user.name() + " vous a ajouté au workshop « " + workshop.name() + " »."));
            return details(workshop);
        });
    }

    public Actor addActor(CurrentUser user, UUID workshopId, String name, Position position) {
        return modify(user, workshopId, workshop -> workshop.addActor(name, position));
    }

    public ExternalSystem addSystem(CurrentUser user, UUID workshopId, String name, Position position) {
        return modify(user, workshopId, workshop -> workshop.addSystem(name, position));
    }

    public StickyNote addNote(CurrentUser user, UUID workshopId, NoteType type, String label, Position position) {
        return modify(user, workshopId, workshop -> workshop.addNote(type, label, position));
    }

    /** Met à jour le texte et/ou la position ; un paramètre nul laisse la valeur inchangée. */
    public BoardElement updateElement(CurrentUser user, UUID workshopId, UUID elementId, String label,
                                      Position position) {
        if (label == null && position == null) {
            throw BusinessException.ruleViolation("Indiquez un nouveau texte ou une nouvelle position.");
        }
        return modify(user, workshopId, workshop -> {
            BoardElement updated = null;
            if (label != null) {
                updated = workshop.renameElement(elementId, label);
            }
            if (position != null) {
                updated = workshop.moveElement(elementId, position);
            }
            return updated;
        });
    }

    public void removeElement(CurrentUser user, UUID workshopId, UUID elementId) {
        modify(user, workshopId, workshop -> {
            workshop.removeElement(elementId);
            return null;
        });
    }

    public Link link(CurrentUser user, UUID workshopId, UUID sourceId, UUID targetId) {
        return modify(user, workshopId, workshop -> workshop.link(sourceId, targetId));
    }

    public void removeLink(CurrentUser user, UUID workshopId, UUID linkId) {
        modify(user, workshopId, workshop -> {
            workshop.removeLink(linkId);
            return null;
        });
    }

    /** Demande un export : le travail est fait en arrière-plan par le Collaboration Service. */
    public UUID requestExport(CurrentUser user, UUID workshopId, ExportFormat format) {
        return unitOfWork.execute(() -> {
            Workshop workshop = requireAccess(workshops.findById(workshopId), user);
            ExportTask task = ExportTask.of(workshop, format, user.id(), clock.instant());
            outbox.exportTask(task);
            return task.jobId();
        });
    }

    /** Envoie un message à tous les autres membres. */
    public void notifyMembers(CurrentUser user, UUID workshopId, String message) {
        unitOfWork.execute(() -> {
            Workshop workshop = requireAccess(workshops.findById(workshopId), user);
            List<UUID> recipients = workshop.memberIds().stream().filter(id -> !id.equals(user.id())).toList();
            if (recipients.isEmpty()) {
                throw BusinessException.ruleViolation("Ce workshop n'a pas encore d'autre membre à prévenir.");
            }
            outbox.notificationTask(notification(workshop, recipients, user.name() + " : " + message.strip()));
            return null;
        });
    }

    private <T> T modify(CurrentUser user, UUID workshopId, Function<Workshop, T> change) {
        return unitOfWork.execute(() -> {
            Workshop workshop = requireAccess(workshops.findByIdForUpdate(workshopId), user);
            T result = change.apply(workshop);
            saveAndPublish(workshop, user);
            return result;
        });
    }

    private void saveAndPublish(Workshop workshop, CurrentUser user) {
        workshops.save(workshop);
        workshop.pullEvents().forEach(event -> outbox.event(
                IntegrationEventMapper.toIntegrationEvent(event, workshop.id(), user, clock.instant())));
    }

    private NotificationTask notification(Workshop workshop, List<UUID> recipients, String message) {
        return new NotificationTask(UUID.randomUUID(), workshop.id(), workshop.name(), recipients, message,
                clock.instant());
    }

    private WorkshopDetails details(Workshop workshop) {
        return new WorkshopDetails(workshop, users.findAllById(workshop.memberIds()));
    }

    private static Workshop requireAccess(java.util.Optional<Workshop> found, CurrentUser user) {
        Workshop workshop = found.orElseThrow(() -> BusinessException.notFound("Workshop introuvable."));
        workshop.requireMember(user.id());
        return workshop;
    }
}
