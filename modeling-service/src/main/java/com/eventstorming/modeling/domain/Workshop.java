package com.eventstorming.modeling.domain;

import com.eventstorming.modeling.domain.DomainEvent.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Racine d'agrégat : une session d'Event Storming et son board.
 * Toute modification d'un élément ou d'un lien passe par elle, ce qui garantit les invariants.
 */
public class Workshop {

    private final UUID id;
    private final String name;
    private final String description;
    private final UUID ownerId;
    private final Instant createdAt;
    private final Set<UUID> memberIds = new LinkedHashSet<>();
    private final Map<UUID, BoardElement> elements = new LinkedHashMap<>();
    private final Map<UUID, Link> links = new LinkedHashMap<>();
    private final List<DomainEvent> pendingEvents = new ArrayList<>();

    private Workshop(UUID id, String name, String description, UUID ownerId, Instant createdAt) {
        this.id = id;
        this.name = Label.require(name, "name");
        this.description = description == null ? "" : description.strip();
        this.ownerId = ownerId;
        this.createdAt = createdAt;
    }

    public static Workshop create(String name, String description, UUID ownerId, Instant now) {
        Workshop workshop = new Workshop(UUID.randomUUID(), name, description, ownerId, now);
        workshop.memberIds.add(ownerId);
        workshop.raise(new WorkshopCreated(workshop.name));
        return workshop;
    }

    /** Recharge un agrégat existant, sans émettre d'événement. */
    public static Workshop restore(UUID id, String name, String description, UUID ownerId, Instant createdAt,
                                   Collection<UUID> memberIds, Collection<BoardElement> elements,
                                   Collection<Link> links) {
        Workshop workshop = new Workshop(id, name, description, ownerId, createdAt);
        workshop.memberIds.addAll(memberIds);
        elements.forEach(element -> workshop.elements.put(element.id(), element));
        links.forEach(link -> workshop.links.put(link.id(), link));
        return workshop;
    }

    public void addMember(UUID userId) {
        if (!memberIds.add(userId)) {
            throw BusinessException.conflict("Cette personne est déjà membre du workshop.");
        }
        raise(new MemberAdded(userId));
    }

    public Actor addActor(String label, Position position) {
        Actor actor = new Actor(UUID.randomUUID(), label, position);
        elements.put(actor.id(), actor);
        raise(new ActorAdded(actor));
        return actor;
    }

    public ExternalSystem addSystem(String label, Position position) {
        ExternalSystem system = new ExternalSystem(UUID.randomUUID(), label, position);
        elements.put(system.id(), system);
        raise(new SystemAdded(system));
        return system;
    }

    public StickyNote addNote(NoteType type, String label, Position position) {
        StickyNote note = new StickyNote(UUID.randomUUID(), type, label, position);
        elements.put(note.id(), note);
        raise(new StickyNoteAdded(note));
        return note;
    }

    public BoardElement renameElement(UUID elementId, String label) {
        BoardElement current = element(elementId);
        BoardElement renamed = current.renamed(label);
        if (!renamed.label().equals(current.label())) {
            elements.put(elementId, renamed);
            raise(new ElementRenamed(renamed, current.label()));
        }
        return renamed;
    }

    public BoardElement moveElement(UUID elementId, Position position) {
        BoardElement current = element(elementId);
        if (current.position().equals(position)) {
            return current;
        }
        BoardElement moved = current.movedTo(position);
        elements.put(elementId, moved);
        raise(new ElementMoved(moved));
        return moved;
    }

    /** Supprime un élément et tous les liens qui le touchent : aucun lien orphelin n'est possible. */
    public void removeElement(UUID elementId) {
        BoardElement removed = element(elementId);
        links.values().stream()
                .filter(link -> link.sourceId().equals(elementId) || link.targetId().equals(elementId))
                .map(Link::id)
                .toList()
                .forEach(this::removeLink);
        elements.remove(elementId);
        raise(new ElementRemoved(removed));
    }

    public Link link(UUID sourceId, UUID targetId) {
        BoardElement source = element(sourceId);
        BoardElement target = element(targetId);
        if (!LinkRules.allows(source.kind(), target.kind())) {
            throw BusinessException.ruleViolation(
                    "Lien interdit en Event Storming : " + source.kind() + " → " + target.kind() + ".");
        }
        boolean exists = links.values().stream()
                .anyMatch(link -> link.sourceId().equals(sourceId) && link.targetId().equals(targetId));
        if (exists) {
            throw BusinessException.conflict("Ces deux éléments sont déjà reliés.");
        }
        Link link = new Link(UUID.randomUUID(), sourceId, targetId);
        links.put(link.id(), link);
        raise(new LinkCreated(link, source, target));
        return link;
    }

    public void removeLink(UUID linkId) {
        Link removed = links.remove(linkId);
        if (removed == null) {
            throw BusinessException.notFound("Lien introuvable dans ce workshop.");
        }
        raise(new LinkRemoved(removed, element(removed.sourceId()), element(removed.targetId())));
    }

    public void requireMember(UUID userId) {
        if (!memberIds.contains(userId)) {
            throw BusinessException.forbidden("Vous n'êtes pas membre de ce workshop.");
        }
    }

    /** Rend les événements en attente et vide la liste. */
    public List<DomainEvent> pullEvents() {
        List<DomainEvent> events = List.copyOf(pendingEvents);
        pendingEvents.clear();
        return events;
    }

    private BoardElement element(UUID elementId) {
        BoardElement element = elements.get(elementId);
        if (element == null) {
            throw BusinessException.notFound("Élément introuvable dans ce workshop.");
        }
        return element;
    }

    private void raise(DomainEvent event) {
        pendingEvents.add(event);
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public UUID ownerId() {
        return ownerId;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Set<UUID> memberIds() {
        return Collections.unmodifiableSet(memberIds);
    }

    public Collection<BoardElement> elements() {
        return Collections.unmodifiableCollection(elements.values());
    }

    public Collection<Link> links() {
        return Collections.unmodifiableCollection(links.values());
    }
}
