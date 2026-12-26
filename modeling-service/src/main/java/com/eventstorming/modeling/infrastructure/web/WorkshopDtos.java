package com.eventstorming.modeling.infrastructure.web;

import com.eventstorming.modeling.application.ExportFormat;
import com.eventstorming.modeling.application.WorkshopService.WorkshopDetails;
import com.eventstorming.modeling.domain.BoardElement;
import com.eventstorming.modeling.domain.ElementKind;
import com.eventstorming.modeling.domain.Link;
import com.eventstorming.modeling.domain.NoteType;
import com.eventstorming.modeling.domain.Position;
import com.eventstorming.modeling.domain.Workshop;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Corps des requêtes et réponses de l'API Workshops. */
public final class WorkshopDtos {

    private WorkshopDtos() {
    }

    public record CreateWorkshopRequest(@NotBlank @Size(max = 120) String name, @Size(max = 500) String description) {
    }

    public record AddMemberRequest(@NotBlank @Email String email) {
    }

    /** x et y sont facultatifs : sans eux, l'élément est posé à l'origine du board. */
    public record AddNamedElementRequest(@NotBlank @Size(max = 120) String name, Double x, Double y) {
    }

    public record AddNoteRequest(@NotNull NoteType type, @NotBlank @Size(max = 120) String label, Double x, Double y) {
    }

    public record UpdateElementRequest(@Size(max = 120) String label, Double x, Double y) {
    }

    public record CreateLinkRequest(@NotNull UUID sourceId, @NotNull UUID targetId) {
    }

    public record ExportRequest(@NotNull ExportFormat format) {
    }

    public record NotifyRequest(@NotBlank @Size(max = 500) String message) {
    }

    public record ExportResponse(UUID jobId, String status) {
    }

    public record ElementResponse(UUID id, ElementKind kind, String label, double x, double y) {

        static ElementResponse of(BoardElement element) {
            return new ElementResponse(element.id(), element.kind(), element.label(),
                    element.position().x(), element.position().y());
        }
    }

    public record LinkResponse(UUID id, UUID sourceId, UUID targetId) {

        static LinkResponse of(Link link) {
            return new LinkResponse(link.id(), link.sourceId(), link.targetId());
        }
    }

    public record MemberResponse(UUID id, String name, String email, boolean owner) {
    }

    public record WorkshopResponse(UUID id, String name, String description, Instant createdAt,
                                   List<MemberResponse> members, List<ElementResponse> elements,
                                   List<LinkResponse> links) {

        static WorkshopResponse of(WorkshopDetails details) {
            Workshop workshop = details.workshop();
            return new WorkshopResponse(workshop.id(), workshop.name(), workshop.description(), workshop.createdAt(),
                    details.members().stream()
                            .map(user -> new MemberResponse(user.id(), user.name(), user.email(),
                                    user.id().equals(workshop.ownerId())))
                            .toList(),
                    workshop.elements().stream().map(ElementResponse::of).toList(),
                    workshop.links().stream().map(LinkResponse::of).toList());
        }
    }

    static Position positionOrOrigin(Double x, Double y) {
        return new Position(x == null ? 0 : x, y == null ? 0 : y);
    }
}
