package com.eventstorming.modeling.infrastructure.web;

import static com.eventstorming.modeling.infrastructure.web.WorkshopDtos.*;

import com.eventstorming.modeling.application.WorkshopService;
import com.eventstorming.modeling.application.WorkshopSummary;
import com.eventstorming.modeling.domain.BusinessException;
import com.eventstorming.modeling.domain.Position;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workshops")
public class WorkshopController {

    private final WorkshopService workshops;

    public WorkshopController(WorkshopService workshops) {
        this.workshops = workshops;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkshopResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateWorkshopRequest request) {
        return WorkshopResponse.of(workshops.create(CurrentUsers.from(jwt), request.name(), request.description()));
    }

    @GetMapping
    public List<WorkshopSummary> list(@AuthenticationPrincipal Jwt jwt) {
        return workshops.list(CurrentUsers.from(jwt));
    }

    @GetMapping("/{id}")
    public WorkshopResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id) {
        return WorkshopResponse.of(workshops.get(CurrentUsers.from(jwt), id));
    }

    @PostMapping("/{id}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkshopResponse addMember(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                                      @Valid @RequestBody AddMemberRequest request) {
        return WorkshopResponse.of(workshops.addMember(CurrentUsers.from(jwt), id, request.email()));
    }

    @PostMapping("/{id}/actors")
    @ResponseStatus(HttpStatus.CREATED)
    public ElementResponse addActor(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                                    @Valid @RequestBody AddNamedElementRequest request) {
        return ElementResponse.of(workshops.addActor(CurrentUsers.from(jwt), id, request.name(),
                positionOrOrigin(request.x(), request.y())));
    }

    @PostMapping("/{id}/systems")
    @ResponseStatus(HttpStatus.CREATED)
    public ElementResponse addSystem(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                                     @Valid @RequestBody AddNamedElementRequest request) {
        return ElementResponse.of(workshops.addSystem(CurrentUsers.from(jwt), id, request.name(),
                positionOrOrigin(request.x(), request.y())));
    }

    @PostMapping("/{id}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    public ElementResponse addNote(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                                   @Valid @RequestBody AddNoteRequest request) {
        return ElementResponse.of(workshops.addNote(CurrentUsers.from(jwt), id, request.type(), request.label(),
                positionOrOrigin(request.x(), request.y())));
    }

    @PatchMapping("/{id}/elements/{elementId}")
    public ElementResponse updateElement(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                                         @PathVariable("elementId") UUID elementId,
                                         @Valid @RequestBody UpdateElementRequest request) {
        if ((request.x() == null) != (request.y() == null)) {
            throw BusinessException.ruleViolation("x et y doivent être fournis ensemble.");
        }
        Position position = request.x() == null ? null : new Position(request.x(), request.y());
        return ElementResponse.of(
                workshops.updateElement(CurrentUsers.from(jwt), id, elementId, request.label(), position));
    }

    @DeleteMapping("/{id}/elements/{elementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeElement(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                              @PathVariable("elementId") UUID elementId) {
        workshops.removeElement(CurrentUsers.from(jwt), id, elementId);
    }

    @PostMapping("/{id}/links")
    @ResponseStatus(HttpStatus.CREATED)
    public LinkResponse link(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                             @Valid @RequestBody CreateLinkRequest request) {
        return LinkResponse.of(workshops.link(CurrentUsers.from(jwt), id, request.sourceId(), request.targetId()));
    }

    @DeleteMapping("/{id}/links/{linkId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeLink(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                           @PathVariable("linkId") UUID linkId) {
        workshops.removeLink(CurrentUsers.from(jwt), id, linkId);
    }

    /** 202 : l'export est produit en arrière-plan, son état se lit sur le Collaboration Service. */
    @PostMapping("/{id}/export")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ExportResponse export(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                                 @Valid @RequestBody ExportRequest request) {
        return new ExportResponse(workshops.requestExport(CurrentUsers.from(jwt), id, request.format()), "QUEUED");
    }

    @PostMapping("/{id}/notifications")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void notifyMembers(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id,
                              @Valid @RequestBody NotifyRequest request) {
        workshops.notifyMembers(CurrentUsers.from(jwt), id, request.message());
    }
}
