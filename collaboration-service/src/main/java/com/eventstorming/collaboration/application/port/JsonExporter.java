package com.eventstorming.collaboration.application.port;

import com.eventstorming.collaboration.application.ExportTask;

public interface JsonExporter {

    String render(ExportTask task);
}
