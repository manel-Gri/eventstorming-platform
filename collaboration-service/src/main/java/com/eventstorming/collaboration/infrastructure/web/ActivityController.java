package com.eventstorming.collaboration.infrastructure.web;

import com.eventstorming.collaboration.application.ActivityService;
import com.eventstorming.collaboration.application.ActivityService.Timeline;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityService activities;

    public ActivityController(ActivityService activities) {
        this.activities = activities;
    }

    /** Historique du workshop et statut de validation (OK, MISSING_AGGREGATE, etc.). */
    @GetMapping
    public Timeline timeline(@AuthenticationPrincipal Jwt jwt, @RequestParam("workshopId") UUID workshopId) {
        return activities.timeline(workshopId, jwt.getTokenValue());
    }
}
