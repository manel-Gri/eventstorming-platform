package com.eventstorming.collaboration.infrastructure.modeling;

import com.eventstorming.collaboration.application.AccessDeniedToWorkshopException;
import com.eventstorming.collaboration.application.NotFoundException;
import com.eventstorming.collaboration.application.port.WorkshopAccess;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Appel synchrone {@code GET /api/workshops/{id}} vers le Modeling Service.
 * Le jeton de l'utilisateur est transmis : c'est le Modeling Service qui décide de l'accès.
 */
@Component
public class RestWorkshopAccess implements WorkshopAccess {

    private final RestClient modeling;

    public RestWorkshopAccess(RestClient.Builder builder, @Value("${app.modeling-service.url}") String url) {
        this.modeling = builder.baseUrl(url).build();
    }

    @Override
    public void requireAccess(UUID workshopId, String bearerToken) {
        try {
            modeling.get()
                    .uri("/api/workshops/{id}", workshopId)
                    .header("Authorization", "Bearer " + bearerToken)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Workshop introuvable.");
        } catch (HttpClientErrorException.Forbidden e) {
            throw new AccessDeniedToWorkshopException();
        }
    }
}
