package com.eventstorming.collaboration.infrastructure.export;

import com.eventstorming.collaboration.application.ExportTask;
import com.eventstorming.collaboration.application.port.JsonExporter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JacksonJsonExporter implements JsonExporter {

    private final ObjectMapper json;

    public JacksonJsonExporter(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public String render(ExportTask task) {
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("workshopId", task.workshopId());
        document.put("name", task.workshopName());
        document.put("exportedAt", task.requestedAt());
        document.put("elements", task.elements());
        document.put("links", task.links());
        try {
            return json.writerWithDefaultPrettyPrinter().writeValueAsString(document);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Export JSON impossible", e);
        }
    }
}
