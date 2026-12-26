package com.eventstorming.collaboration.infrastructure.web;

import com.eventstorming.collaboration.application.ExportService;
import com.eventstorming.collaboration.domain.ExportDocument;
import com.eventstorming.collaboration.domain.ExportFormat;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exports")
public class ExportController {

    public record ExportResponse(UUID id, UUID workshopId, ExportFormat format, String fileName, Instant requestedAt,
                                 Instant completedAt) {

        static ExportResponse of(ExportDocument document) {
            return new ExportResponse(document.id(), document.workshopId(), document.format(), document.fileName(),
                    document.requestedAt(), document.completedAt());
        }
    }

    private final ExportService exports;

    public ExportController(ExportService exports) {
        this.exports = exports;
    }

    @GetMapping
    public List<ExportResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam("workshopId") UUID workshopId) {
        return exports.list(workshopId, jwt.getTokenValue()).stream().map(ExportResponse::of).toList();
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<byte[]> download(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id) {
        ExportDocument document = exports.get(id, jwt.getTokenValue());
        return ResponseEntity.ok()
                .header("Content-Type", document.format().mediaType() + ";charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"" + document.fileName() + "\"")
                .body(document.content().getBytes(StandardCharsets.UTF_8));
    }
}
